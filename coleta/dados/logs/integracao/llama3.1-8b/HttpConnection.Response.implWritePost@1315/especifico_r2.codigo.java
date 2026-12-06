private static void implWritePost(HttpConnection.Request req, BufferedWriter w, OutputStream outputStream) throws IOException {
    writePostHeaders(req, w);
    writePostBody(req, outputStream);
}

private static void writePostHeaders(HttpConnection.Request req, BufferedWriter w) throws IOException {
    final Collection<Connection.KeyVal> data = req.data();
    final String boundary = req.mimeBoundary;

    if (boundary != null) { // a multipart post
        writeBoundary(w, boundary);
        for (Connection.KeyVal keyVal : data) {
            writeMultipartField(w, keyVal);
        }
        writeBoundary(w, boundary);
    } else if (req.body != null) { // a single body (bytes or plain text)
        if (req.body instanceof String) {
            w.write((String) req.body);
        } else if (req.body instanceof InputStream) {
            DataUtil.crossStreams((InputStream) req.body, outputStream);
            outputStream.flush();
        } else {
            throw new IllegalStateException();
        }
    } else { // regular form data (application/x-www-form-urlencoded)
        writeFormUrlEncodedData(w, data);
    }
}

private static void writeBoundary(BufferedWriter w, String boundary) throws IOException {
    w.write("--");
    w.write(boundary);
    w.write("\r\n");
}

private static void writeMultipartField(BufferedWriter w, Connection.KeyVal keyVal) throws IOException {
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

private static void writeFormUrlEncodedData(BufferedWriter w, Collection<Connection.KeyVal> data) throws IOException {
    boolean first = true;
    for (Connection.KeyVal keyVal : data) {
        if (!first) w.append('&');
        else first = false;

        w.write(URLEncoder.encode(keyVal.key(), req.postDataCharset()));
        w.write('=');
        w.write(URLEncoder.encode(keyVal.value(), req.postDataCharset()));
    }
}

private static void writePostBody(HttpConnection.Request req, OutputStream outputStream) throws IOException {
    if (req.body != null) {
        if (req.body instanceof String) {
            w.write((String) req.body);
        } else if (req.body instanceof InputStream) {
            DataUtil.crossStreams((InputStream) req.body, outputStream);
            outputStream.flush();
        } else {
            throw new IllegalStateException();
        }
    }
}

private static void writePostHeaders(HttpConnection.Request req, BufferedWriter w) throws IOException;
private static void writeBoundary(BufferedWriter w, String boundary) throws IOException;
private static void writeMultipartField(BufferedWriter w, Connection.KeyVal keyVal) throws IOException;
private static void writeFormUrlEncodedData(BufferedWriter w, Collection<Connection.KeyVal> data) throws IOException;
private static void writePostBody(HttpConnection.Request req, OutputStream outputStream) throws IOException;