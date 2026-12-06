private static void implWritePost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
    writeMultipartPost(req, w, outputStream);
    writePostBody(req, w, outputStream);
}

private static void writeMultipartPost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
    final Collection<Connection.KeyVal> data = req.data();
    final String boundary = req.mimeBoundary;

    if (boundary != null) {
        writeMultipartBoundary(w, boundary);
        for (Connection.KeyVal keyVal : data) {
            writeMultipartPart(w, keyVal, boundary);
        }
        writeMultipartBoundary(w, boundary);
    }
}

private static void writeMultipartBoundary(final BufferedWriter w, final String boundary) throws IOException {
    w.write("--");
    w.write(boundary);
    w.write("\r\n");
}

private static void writeMultipartPart(final BufferedWriter w, final Connection.KeyVal keyVal, final String boundary) throws IOException {
    w.write("Content-Disposition: form-data; name=\"");
    w.write(encodeMimeName(keyVal.key()));
    w.write("\"");
    final InputStream input = keyVal.inputStream();
    if (input != null) {
        w.write("; filename=\"");
        w.write(encodeMimeName(keyVal.value()));
        w.write("\"\r\nContent-Type: ");
        String contentType = keyVal.contentType();
        if (contentType != null)
            validateMimeContentType(contentType);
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

private static void writePostBody(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
    if (req.body != null) {
        if (req.body instanceof String) {
            w.write((String) req.body);
        } else if (req.body instanceof InputStream) {
            DataUtil.crossStreams((InputStream) req.body, outputStream);
            outputStream.flush();
        } else {
            throw new IllegalStateException();
        }
    } else {
        writeFormData(req, w, outputStream);
    }
}

private static void writeFormData(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
    boolean first = true;
    for (Connection.KeyVal keyVal : req.data()) {
        if (!first) w.append('&');
        else first = false;

        w.write(URLEncoder.encode(keyVal.key(), req.postDataCharset()));
        w.write('=');
        w.write(URLEncoder.encode(keyVal.value(), req.postDataCharset()));
    }
}