private static void writePost(final HttpConnection.Request req, final OutputStream outputStream) throws IOException {
    try (OutputStreamWriter osw = new OutputStreamWriter(outputStream, req.postDataCharset());
         BufferedWriter w = new BufferedWriter(osw)) {
        implWritePost(req, w, outputStream);
    }
}

private static void implWritePost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
    final Collection<Connection.KeyVal> data = req.data();
    final String boundary = req.mimeBoundary;

    boolean isMultipart = boundary != null;
    if (isMultipart) {
        writeMultipartPost(req, w, outputStream, boundary);
    } else {
        writeSinglePost(req, w, outputStream);
    }
}

private static void writeMultipartPost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream, final String boundary) throws IOException {
    for (Connection.KeyVal keyVal : req.data()) {
        w.write("--");
        w.write(boundary);
        w.write("\r\n");
        w.write("Content-Disposition: form-data; name=\"");
        w.write(encodeMimeName(keyVal.key()));
        w.write("\"");
        final InputStream input = keyVal.inputStream();
        if (input != null) {
            w.write("; filename=\"");
            w.write(encodeMimeName(keyVal.value()));
            w.write("\"\r\nContent-Type: ");
            String contentType = keyVal.contentType();
            if (contentType != null) {
                validateMimeContentType(contentType);
                w.write(contentType);
            } else {
                w.write(DefaultUploadType);
            }
            w.write("\r\n\r\n");
            w.flush();
            DataUtil.crossStreams(input, outputStream);
            outputStream.flush();
        } else {
            w.write("\r\n\r\n");
            w.write(keyVal.value());
        }
        w.write("\r\n");
    }
    w.write("--");
    w.write(boundary);
    w.write("--");
}

private static void writeSinglePost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
    if (req.body instanceof String) {
        w.write((String) req.body);
    } else if (req.body instanceof InputStream) {
        DataUtil.crossStreams((InputStream) req.body, outputStream);
        outputStream.flush();
    } else {
        throw new IllegalStateException();
    }
}

private static void serialiseRequestUrl(Connection.Request req) throws IOException {
    UrlBuilder in = new UrlBuilder(req.url());

    for (Connection.KeyVal keyVal : req.data()) {
        Validate.isFalse(keyVal.hasInputStream(), "InputStream data not supported in URL query string.");
        in.appendKeyVal(keyVal);
    }
    req.url(in.build());
    req.data().clear(); // moved into url as get params
}