private void implWritePost(HttpConnection.Request req, BufferedWriter w, OutputStream outputStream) throws IOException {
    final Collection<Connection.KeyVal> data = req.data();
    final String boundary = req.mimeBoundary;

    if (boundary != null) { // a multipart post
        writeMultipartPost(w, data, boundary);
    } else if (req.body != null) { // a single body (bytes or plain text);  data will be in query string
        writeSingleBodyPost(w, req.body);
    } else { // regular form data (application/x-www-form-urlencoded)
        writeUrlEncodedPost(w, data);
    }
}

private void writeMultipartPost(BufferedWriter w, Collection<Connection.KeyVal> data, String boundary) throws IOException {
    for (Connection.KeyVal keyVal : data) {
        w.write("--");
        w.write(boundary);
        w.write("\r\n");
        w.write("Content-Disposition: form-data; name=\"");
        w.write(encodeMimeName(keyVal.key())); // encodes " to %22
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
    w.write("--");
    w.write(boundary);
    w.write("--");
}

private void writeSingleBodyPost(BufferedWriter w, @Nullable String body) throws IOException {
    if (body != null) {
        w.write(body);
    } else if (req.body instanceof InputStream) {
        DataUtil.crossStreams((InputStream) req.body, outputStream);
        outputStream.flush();
    } else {
        throw new IllegalStateException();
    }
}

private void writeUrlEncodedPost(BufferedWriter w, Collection<Connection.KeyVal> data) throws IOException {
    boolean first = true;
    for (Connection.KeyVal keyVal : data) {
        if (!first) w.append('&');
        else first = false;

        w.write(URLEncoder.encode(keyVal.key(), req.postDataCharset()));
        w.write('=');
        w.write(URLEncoder.encode(keyVal.value(), req.postDataCharset()));
    }
}