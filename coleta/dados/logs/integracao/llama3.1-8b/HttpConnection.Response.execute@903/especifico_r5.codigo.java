@Override
public Connection.Response execute() throws IOException {
    res = Response.execute(req);
    return res;
}

private static class ExecuteResult {
    final Response response;
    final int numRedirects;

    ExecuteResult(Response response, int numRedirects) {
        this.response = response;
        this.numRedirects = numRedirects;
    }
}

private ExecuteResult executeWithRedirects() throws IOException {
    Validate.isTrue(req.executing.tryLock(), "Multiple threads were detected trying to execute the same request concurrently. Make sure to use Connection#newRequest() and do not share an executing request between threads.");
    Validate.notNullParam(req, "req");
    URL url = req.url();
    Validate.notNull(url, "URL must be specified to connect");

    // set up the request for execution
    if (!req.data().isEmpty() && (!req.method().hasBody() || req.body != null))
        serialiseRequestUrl(req);
    else if (req.method().hasBody())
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

            return executeWithRedirects();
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

    return new ExecuteResult(res, res.numRedirects + 1);
}

Response executeExecuteResult(ExecuteResult result) throws IOException {
    Response res = result.response;
    if (result.numRedirects >= MAX_REDIRECTS)
        throw new IOException(String.format("Too many redirects occurred trying to load URL %s", res.url()));
    res.prepareResponse(res.headers(), null);
    res.charset = DataUtil.getCharsetFromContentType(res.contentType); // may be null, readInputStream deals with it
    return res;
}

@Override
public Connection.Response execute() throws IOException {
    ExecuteResult result = executeWithRedirects();
    return executeExecuteResult(result);
}