private static void implWritePost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
    final Collection<Connection.KeyVal> data = req.data();
    final String boundary = req.mimeBoundary;

    if (boundary != null) { // a multipart post
        writeMultipartFormData(w, outputStream, data, boundary);
    } else if (req.body != null) { // a single body (bytes or plain text); data will be in query string
        writeRequestBody(w, outputStream, req.body, req.postDataCharset());
    } else { // regular form data (application/x-www-form-urlencoded)
        writeFormData(w, data, req.postDataCharset());
    }
}

private static void writeMultipartFormData(BufferedWriter w, OutputStream outputStream, Collection<Connection.KeyVal> data, String boundary) throws IOException {
    for (Connection.KeyVal keyVal : data) {
        writeMultipartPart(w, outputStream, keyVal, boundary);
    }
    w.write("\r\n");
    w.write("--");
    w.write(boundary);
    w.write("--");
    w.flush();
}

private static void writeMultipartPart(BufferedWriter w, OutputStream outputStream, Connection.KeyVal keyVal, String boundary) throws IOException {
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
        }
        w.write(contentType != null ? contentType : DefaultUploadType);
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

private static void writeRequestBody(BufferedWriter w, OutputStream outputStream, Object body, String charset) throws IOException {
    if (body instanceof String) {
        w.write((String) body);
    } else if (body instanceof InputStream) {
        DataUtil.crossStreams((InputStream) body, outputStream);
        outputStream.flush();
    } else {
        throw new IllegalStateException("Unsupported body type: " + body.getClass().getName());
    }
}

private static void writeFormData(BufferedWriter w, Collection<Connection.KeyVal> data, String charset) throws IOException {
    boolean first = true;
    for (Connection.KeyVal keyVal : data) {
        if (!first) {
            w.append('&');
        } else {
            first = false;
        }
        w.write(URLEncoder.encode(keyVal.key(), charset));
        w.write('=');
        w.write(URLEncoder.encode(keyVal.value(), charset));
    }
}