private static void implWritePost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
    final Collection<Connection.KeyVal> data = req.data();
    final String boundary = req.mimeBoundary;

    if (boundary != null) { // a multipart post
        for (Connection.KeyVal keyVal : data) {
            writeMultipartField(w, boundary, keyVal);
            if (keyVal.inputStream() != null) {
                DataUtil.crossStreams(keyVal.inputStream(), outputStream);
                outputStream.flush();
            }
        }
        w.write("\r\n--" + boundary + "--\r\n");
    } else if (req.body != null) { // a single body (bytes or plain text); data will be in query string
        if (req.body instanceof String) {
            w.write((String) req.body);
        } else if (req.body instanceof InputStream) {
            DataUtil.crossStreams((InputStream) req.body, outputStream);
            outputStream.flush();
        } else {
            throw new IllegalStateException("Unsupported body type");
        }
    } else { // regular form data (application/x-www-form-urlencoded)
        boolean first = true;
        for (Connection.KeyVal keyVal : data) {
            if (!first) {
                w.write('&');
            } else {
                first = false;
            }
            w.write(URLEncoder.encode(keyVal.key(), req.postDataCharset()));
            w.write('=');
            w.write(URLEncoder.encode(keyVal.value(), req.postDataCharset()));
        }
    }
    w.flush();
}

private static void writeMultipartField(BufferedWriter w, String boundary, Connection.KeyVal keyVal) throws IOException {
    w.write("--" + boundary + "\r\n");
    w.write("Content-Disposition: form-data; name=\"" + encodeMimeName(keyVal.key()) + "\"");
    if (keyVal.inputStream() != null) {
        w.write("; filename=\"" + encodeMimeName(keyVal.value()) + "\"\r\n");
        String contentType = keyVal.contentType();
        if (contentType != null) {
            validateMimeContentType(contentType);
            w.write("Content-Type: " + contentType + "\r\n");
        } else {
            w.write("Content-Type: " + DefaultUploadType + "\r\n");
        }
        w.write("\r\n");
    } else {
        w.write("\r\n\r\n");
    }
    w.flush();
}