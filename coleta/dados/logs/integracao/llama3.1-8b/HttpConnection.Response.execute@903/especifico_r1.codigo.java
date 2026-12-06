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
    Response res = executeRequest(executor, startTime);
    res.executed = true;
    return res;
}

private Response executeRequest(RequestExecutor executor, long startTime) throws IOException {
    Response res = executor.execute();
    if (res == null) {
        throw new IOException("Request failed");
    }
    res.prepareResponse(executor.responseHeaders(), null);
    return res;
}

private boolean shouldFollowRedirect(Response response, Response previousResponse) {
    Method nextMethod = redirectMethod(response.statusCode, req.method());
    if (nextMethod != null && response.hasHeader(LOCATION) && req.followRedirects()) {
        if (nextMethod == req.method() && (req.body instanceof InputStream || needsMultipart(req)))
            throw new IOException("Cannot follow redirect with a streamed request body; disable followRedirects and resend with a fresh stream");

        if (nextMethod != req.method()) {
            req.method(nextMethod);
            req.data().clear();
            req.requestBody(null);
            for (String header : REDIRECT_CONTENT_HEADERS)
                req.removeHeader(header);
        }

        String location = response.header(LOCATION);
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

        return true;
    }
    return false;
}

private Response handleRedirect(Response response, Response previousResponse) throws IOException {
    if (shouldFollowRedirect(response, previousResponse)) {
        return executeRequest(RequestDispatch.get(req, response), System.nanoTime());
    } else {
        return response;
    }
}

private Response processResponse(Response response) throws IOException {
    // check that we can handle the returned content type; if not, abort before fetching it
    String contentType = response.contentType();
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

    response.charset = DataUtil.getCharsetFromContentType(response.contentType); // may be null, readInputStream deals with it
    return response;
}

private Response handleIOException(Response response) throws IOException {
    if ((response.statusCode < 200 || response.statusCode >= 400) && !req.ignoreHttpErrors())
        throw new HttpStatusException("HTTP error fetching URL", response.statusCode, req.url().toString());
    return response;
}

private Response handleContentLength(Response response) throws IOException {
    if (response.contentLength != 0 && req.method() != HEAD) { // -1 means unknown, chunked. sun throws an IO exception on 500 response with no content when trying to read body
        InputStream stream = executor.responseBody();
        if (response.hasHeaderWithValue(CONTENT_ENCODING, "gzip"))
            stream = new GZIPInputStream(stream);
        else if (response.hasHeaderWithValue(CONTENT_ENCODING, "deflate"))
            stream = new InflaterInputStream(stream, new Inflater(true));

        response.bodyStream = ControllableInputStream.wrap(
            stream, DefaultBufferSize, req.maxBodySize())
            .timeout(startTime, req.timeout());

        // todo: for compressed responses, count transport progress before decoding so processed bytes and Content-Length use the same representation
        if (req.responseProgress != null) // set response progress listener
            response.bodyStream.onProgress(response.contentLength, req.responseProgress, response);
    } else {
        response.byteData = DataUtil.emptyByteBuffer();
    }
    return response;
}