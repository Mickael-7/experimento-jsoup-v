public class HttpConnection {
    // ...

    @Override
    public Connection.Response execute() throws IOException {
        Validate.isTrue(req.executing.tryLock(), "Multiple threads were detected trying to execute the same request concurrently. Make sure to use Connection#newRequest() and do not share an executing request between threads.");
        Validate.notNullParam(req, "req");
        URL url = req.url();
        Validate.notNull(url, "URL must be specified to connect");
        String protocol = url.getProtocol();
        if (!protocol.equals("http") && !protocol.equals("https"))
            throw new MalformedURLException("Only http & https protocols supported");
        final boolean supportsBody = req.method().hasBody();
        final boolean hasBody = req.body != null;
        if (!supportsBody)
            Validate.isFalse(hasBody, "Cannot set a request body for HTTP method " + req.method());

        // set up the request for execution
        if (!req.data().isEmpty() && (!supportsBody || hasBody))
            serialiseRequestUrl(req);
        else if (supportsBody)
            setOutputContentType(req);

        long startTime = System.nanoTime();
        RequestExecutor executor = RequestDispatch.get(req, null);
        Response res = null;
        try {
            res = executor.execute();

            Method nextMethod = redirectMethod(res.statusCode, req.method());
            if (nextMethod != null && res.hasHeader(LOCATION) && req.followRedirects()) {
                if (nextMethod == req.method() && (req.body instanceof InputStream || needsMultipart(req)))
                    throw new IOException("Cannot follow redirect with a streamed request body; disable followRedirects and resend with a fresh stream");

                if (nextMethod != req.method()) {
                    req.method(nextMethod);
                    req.data().clear();
                    req.requestBody(null);
                    for (String header : REDIRECT_CONTENT_HEADERS)
                        req.removeHeader(header);
                }

                String location = res.header(LOCATION);
                Validate.notNull(location);
                URL redir = StringUtil.resolve(req.url(), location);
                if (!sameOrigin(req.url(), redir)) {
                    // remove sensitive headers; defense-in-depth against open redirects
                    req.removeHeader("Authorization");
                    req.removeHeader("Cookie");
                    req.removeHeader("Cookie2");
                    req.cookies().clear();
                }
                req.url(redir);

                return execute(req, res);
            }
            if ((res.statusCode < 200 || res.statusCode >= 400) && !req.ignoreHttpErrors())
                throw new HttpStatusException("HTTP error fetching URL", res.statusCode, req.url().toString());

            // check that we can handle the returned content type; if not, abort before fetching it
            String contentType = res.contentType();
            boolean isText = contentType != null && contentType.regionMatches(true, 0, "text/", 0, 5);
            boolean isXml = contentType != null && xmlContentTypeRxp.matcher(contentType).matches();

            if (contentType != null
                    && !req.ignoreContentType()
                    && !isText
                    && !isXml
                    )
                throw new UnsupportedMimeTypeException("Unhandled content type. Must be a text or XML media type",
                        contentType, req.url().toString());

            // switch to the XML parser if content type is xml and not parser not explicitly set
            if (isXml) {
                if (!req.parserDefined) req.parser(Parser.xmlParser());
            }

            res.charset = DataUtil.getCharsetFromContentType(res.contentType); // may be null, readInputStream deals with it
            if (res.contentLength != 0 && req.method() != HEAD) { // -1 means unknown, chunked. sun throws an IO exception on 500 response with no content when trying to read body
                InputStream stream = executor.responseBody();
                if (res.hasHeaderWithValue(CONTENT_ENCODING, "gzip"))
                    stream = new GZIPInputStream(stream);
                else if (res.hasHeaderWithValue(CONTENT_ENCODING, "deflate"))
                    stream = new InflaterInputStream(stream, new Inflater(true));
                
                res.bodyStream = ControllableInputStream.wrap(
                    stream, DefaultBufferSize, req.maxBodySize())
                    .timeout(startTime, req.timeout());

                // todo: for compressed responses, count transport progress before decoding so processed bytes and Content-Length use the same representation
                if (req.responseProgress != null) // set response progress listener
                    res.bodyStream.onProgress(res.contentLength, req.responseProgress, res);
            } else {
                res.byteData = DataUtil.emptyByteBuffer();
            }
        } catch (IOException e) {
            if (res != null) res.safeClose(); // will be non-null if got to conn
            throw e;
        } finally {
            req.executing.unlock();

            // detach any thread local auth delegate
            if (req.authenticator != null)
                AuthenticationHandler.handler.remove();
        }

        res.executed = true;
        return res;
    }

    private Response prepareResponse(Map<String, List<String>> resHeaders) throws IOException {
        processResponseHeaders(resHeaders); // includes cookie key/val read during header scan
        CookieUtil.storeCookies(req, this, url, resHeaders); // add set cookies to cookie store

        return this;
    }

    private void processResponseHeaders(Map<String, List<String>> resHeaders) {
        for (Map.Entry<String, List<String>> entry : resHeaders.entrySet()) {
            String name = entry.getKey();
            if (name == null)
                continue; // http/1.1 line

            List<String> values = entry.getValue();
            for (String value : values) {
                addHeader(name, fixHeaderEncoding(value));
            }
        }
    }

    @Override
    public Connection.Response readFully() throws IOException {
        Validate.isTrue(executed, "Request must be executed (with .execute(), .get(), or .post() before getting response body");
        if (bodyStream != null && byteData == null) {
            Validate.isFalse(inputStreamRead, "Request has already been read (with .parse())");
            try {
                byteData = DataUtil.readToByteBuffer(bodyStream, req.maxBodySize());
                truncated |= bodyStream.isTruncated();
            } finally {
                inputStreamRead = true;
                safeClose();
            }
        }
        return this;
    }

    @Override
    public String body() {
        readByteDataUnchecked();
        Validate.notNull(byteData);
        // charset gets set from header on execute, and from meta-equiv on parse. parse may not have happened yet
        String body = (charset == null ? UTF_8 : Charset.forName(charset))
            .decode(byteData).toString();
        ((Buffer)byteData).rewind(); // cast to avoid covariant return type change in jdk9
        return body;
    }

    @Override
    public byte[] bodyAsBytes() {
        readByteDataUnchecked();
        Validate.notNull(byteData);
        Validate.isTrue(byteData.hasArray()); // we made it, so it should

        byte[] array = byteData.array();
        int offset = byteData.arrayOffset();
        int length = byteData.limit();

        if (offset == 0 && length == array.length) { // exact, just return it
            return array;
        } else { // trim to size
            byte[] exactArray = new byte[length];
            System.arraycopy(array, offset, exactArray, 0, length);
            return exactArray;
        }
    }

    @Override
    public BufferedInputStream bodyStream() {
        Validate.isTrue(executed, "Request must be executed (with .execute(), .get(), or .post() before getting response body");

        // if we have read to bytes (via readFully), return those as a stream.
        if (byteData != null) {
            return new BufferedInputStream(
                new ByteArrayInputStream(byteData.array(), 0, byteData.limit()),
                DefaultBufferSize);
        }

        Validate.isFalse(inputStreamRead, "Request has already been read");
        Validate.notNull(bodyStream);
        inputStreamRead = true;
        return bodyStream.inputStream();
    }
}

public class Response extends HttpConnection.Base<Connection.Response> implements Connection.Response {
    // ...

    public static Response execute(HttpConnection.Request req, @Nullable Response prevRes) throws IOException {
        // ...
    }

    public static Response execute(HttpConnection.Request req) throws IOException {
        return execute(req, null);
    }

    // Move the response creation logic to a separate method
    private Response createResponse(Map<String, List<String>> resHeaders) throws IOException {
        prepareResponse(resHeaders);
        return this;
    }

    public static Response execute(HttpConnection.Request req, @Nullable Response prevRes) throws IOException {
        // ...
        res = executor.execute();
        // ...
        return res;
    }

    // ...
}