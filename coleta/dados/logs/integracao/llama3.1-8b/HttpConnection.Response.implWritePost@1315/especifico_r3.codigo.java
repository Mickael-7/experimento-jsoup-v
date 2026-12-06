private void implWritePost(HttpConnection.Request req, BufferedWriter w, OutputStream outputStream) throws IOException {
    final Collection<Connection.KeyVal> data = req.data();
    final String boundary = req.mimeBoundary;

    if (boundary != null) {
        writeMultipartPost(req, w, outputStream, boundary);
    } else if (req.body != null) {
        writeSingleBodyPost(req, w, outputStream);
    } else {
        writeFormUrlEncodedPost(req, w, outputStream);
    }
}

private void writeMultipartPost(HttpConnection.Request req, BufferedWriter w, OutputStream outputStream, String boundary) throws IOException {
    for (Connection.KeyVal keyVal : data) {
        w.write("--");
        w.write(boundary);
        w.write("\r\n");
        writeMultipartField(w, keyVal.key(), keyVal.value());
        if (keyVal.hasInputStream()) {
            writeMultipartFile(w, keyVal.key(), keyVal.filename(), keyVal.inputStream());
        }
        w.write("\r\n");
    }
    w.write("--");
    w.write(boundary);
    w.write("--");
}

private void writeMultipartField(BufferedWriter w, String key, String value) throws IOException {
    w.write("Content-Disposition: form-data; name=\"");
    w.write(encodeMimeName(key));
    w.write("\"");
    w.write("\r\n");
    w.write("Content-Type: ");
    String contentType = keyVal.contentType();
    if (contentType != null) {
        validateMimeContentType(contentType);
        w.write(contentType);
    } else {
        w.write(DefaultUploadType);
    }
    w.write("\r\n\r\n");
    w.write(value);
}

private void writeMultipartFile(BufferedWriter w, String key, String filename, InputStream inputStream) throws IOException {
    w.write("Content-Disposition: form-data; name=\"");
    w.write(encodeMimeName(key));
    w.write("\"; filename=\"");
    w.write(encodeMimeName(filename));
    w.write("\"\r\n");
    w.write("Content-Type: ");
    String contentType = keyVal.contentType();
    if (contentType != null) {
        validateMimeContentType(contentType);
        w.write(contentType);
    } else {
        w.write(DefaultUploadType);
    }
    w.write("\r\n\r\n");
    DataUtil.crossStreams(inputStream, outputStream);
    outputStream.flush();
}

private void writeSingleBodyPost(HttpConnection.Request req, BufferedWriter w, OutputStream outputStream) throws IOException {
    if (req.body instanceof String) {
        w.write((String) req.body);
    } else if (req.body instanceof InputStream) {
        DataUtil.crossStreams((InputStream) req.body, outputStream);
        outputStream.flush();
    } else {
        throw new IllegalStateException();
    }
}

private void writeFormUrlEncodedPost(HttpConnection.Request req, BufferedWriter w, OutputStream outputStream) throws IOException {
    boolean first = true;
    for (Connection.KeyVal keyVal : data) {
        if (!first) {
            w.append('&');
        } else {
            first = false;
        }
        w.write(URLEncoder.encode(keyVal.key(), req.postDataCharset()));
        w.write('=');
        w.write(URLEncoder.encode(keyVal.value(), req.postDataCharset()));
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

static void processResponseHeaders(Map<String, List<String>> resHeaders) {
    for (Map.Entry<String, List<String>> entry : resHeaders.entrySet()) {
        String name = entry.getKey();
        if (name == null) {
            continue; // http/1.1 line
        }

        List<String> values = entry.getValue();
        for (String value : values) {
            addHeader(name, fixHeaderEncoding(value));
        }
    }
}