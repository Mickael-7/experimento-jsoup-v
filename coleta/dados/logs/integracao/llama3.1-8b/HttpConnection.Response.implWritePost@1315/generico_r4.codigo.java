private static void implWritePost(HttpConnection.Request req, BufferedWriter w, OutputStream outputStream) throws IOException {
    final Collection<Connection.KeyVal> data = req.data();
    final String boundary = req.mimeBoundary;

    if (boundary != null) {
        writeMultipartPost(req, w, outputStream);
    } else {
        writeUrlEncodedPost(req, w, outputStream);
    }
}

private static void writeMultipartPost(HttpConnection.Request req, BufferedWriter w, OutputStream outputStream) throws IOException {
    String boundary = req.mimeBoundary;
    for (Connection.KeyVal keyVal : req.data()) {
        w.write("--");
        w.write(boundary);
        w.write("\r\n");
        writeMultipartField(w, keyVal);
        w.write("\r\n");
    }
    w.write("--");
    w.write(boundary);
    w.write("--");
    writePostBody(req, outputStream);
}

private static void writeUrlEncodedPost(HttpConnection.Request req, BufferedWriter w, OutputStream outputStream) throws IOException {
    for (Connection.KeyVal keyVal : req.data()) {
        w.write(keyVal.key());
        w.write("=");
        w.write(keyVal.value());
        w.write("&");
    }
    writePostBody(req, outputStream);
}

private static void writeMultipartField(BufferedWriter w, Connection.KeyVal keyVal) throws IOException {
    w.write("Content-Disposition: form-data; name=\"");
    w.write(encodeMimeName(keyVal.key()));
    w.write("\"");
    w.write("\r\n");
    if (keyVal.hasInputStream()) {
        w.write("Content-Type: ");
        String contentType = keyVal.contentType();
        if (contentType != null) {
            validateMimeContentType(contentType);
        }
        w.write(contentType != null ? contentType : DefaultUploadType);
        w.write("\r\n");
        writeMultipartFile(w, keyVal);
    } else {
        w.write("\r\n");
        w.write(keyVal.value());
    }
    w.write("\r\n");
}

private static void writeMultipartFile(BufferedWriter w, Connection.KeyVal keyVal) throws IOException {
    String boundary = keyVal.request().mimeBoundary;
    w.write("--");
    w.write(boundary);
    w.write("\r\n");
    w.write("Content-Disposition: form-data; name=\"");
    w.write(encodeMimeName(keyVal.key()));
    w.write("\"; filename=\"");
    w.write(encodeMimeName(keyVal.value()));
    w.write("\"\r\n");
    w.write("Content-Type: ");
    String contentType = keyVal.contentType();
    if (contentType != null) {
        validateMimeContentType(contentType);
    }
    w.write(contentType != null ? contentType : DefaultUploadType);
    w.write("\r\n\r\n");
}

private static void writePostBody(HttpConnection.Request req, OutputStream outputStream) throws IOException {
    if (req.body instanceof String) {
        w.write((String) req.body);
    } else if (req.body instanceof InputStream) {
        DataUtil.crossStreams((InputStream) req.body, outputStream);
        outputStream.flush();
    } else {
        throw new IllegalStateException();
    }
}