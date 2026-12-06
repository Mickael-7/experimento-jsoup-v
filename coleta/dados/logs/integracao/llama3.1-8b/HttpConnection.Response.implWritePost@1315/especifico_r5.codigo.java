private static void writePost(final HttpConnection.Request req, final OutputStream outputStream) throws IOException {
    writePostImpl(req, outputStream);
}

private static void writePostImpl(final HttpConnection.Request req, final OutputStream outputStream) throws IOException {
    final Collection<Connection.KeyVal> data = req.data();
    final String boundary = req.mimeBoundary;

    if (boundary != null) {
        writeMultipartPost(req, outputStream, boundary);
    } else if (req.body != null) {
        writeSingleBodyPost(req, outputStream);
    } else {
        writeFormUrlEncodedPost(req, outputStream);
    }
}

private static void writeMultipartPost(final HttpConnection.Request req, final OutputStream outputStream, final String boundary) throws IOException {
    for (Connection.KeyVal keyVal : data) {
        writeMultipartPart(keyVal, outputStream, boundary);
    }
    writeBoundaryFooter(outputStream, boundary);
}

private static void writeMultipartPart(final Connection.KeyVal keyVal, final OutputStream outputStream, final String boundary) throws IOException {
    writeBoundary(outputStream, boundary);
    writeContentDisposition(keyVal, outputStream);
    writeContentType(keyVal, outputStream);
    writeContent(outputStream, keyVal);
}

private static void writeBoundaryFooter(final OutputStream outputStream, final String boundary) throws IOException {
    writeBoundary(outputStream, boundary);
    writeBoundary(outputStream, boundary);
}

private static void writeBoundary(final OutputStream outputStream, final String boundary) throws IOException {
    writeLine(outputStream, "--");
    writeLine(outputStream, boundary);
}

private static void writeContentDisposition(final Connection.KeyVal keyVal, final OutputStream outputStream) throws IOException {
    writeLine(outputStream, "Content-Disposition: form-data; name=\"");
    writeLine(outputStream, encodeMimeName(keyVal.key()));
    writeLine(outputStream, "\"");
}

private static void writeContentType(final Connection.KeyVal keyVal, final OutputStream outputStream) throws IOException {
    String contentType = keyVal.contentType();
    if (contentType != null) {
        validateMimeContentType(contentType);
        writeLine(outputStream, "Content-Type: ");
        writeLine(outputStream, contentType);
    } else {
        writeLine(outputStream, "Content-Type: ");
        writeLine(outputStream, DefaultUploadType);
    }
}

private static void writeContent(final OutputStream outputStream, final Connection.KeyVal keyVal) throws IOException {
    if (keyVal.inputStream() != null) {
        DataUtil.crossStreams(keyVal.inputStream(), outputStream);
        outputStream.flush();
    } else {
        writeLine(outputStream, keyVal.value());
    }
}

private static void writeSingleBodyPost(final HttpConnection.Request req, final OutputStream outputStream) throws IOException {
    if (req.body instanceof String) {
        writeLine(outputStream, (String) req.body);
    } else if (req.body instanceof InputStream) {
        DataUtil.crossStreams((InputStream) req.body, outputStream);
        outputStream.flush();
    }
}

private static void writeFormUrlEncodedPost(final HttpConnection.Request req, final OutputStream outputStream) throws IOException {
    for (Connection.KeyVal keyVal : data) {
        writeLine(outputStream, URLEncoder.encode(keyVal.key(), req.postDataCharset()));
        writeLine(outputStream, "=");
        writeLine(outputStream, URLEncoder.encode(keyVal.value(), req.postDataCharset()));
    }
}

private static void writeLine(final OutputStream outputStream, final String line) throws IOException {
    outputStream.write(line.getBytes());
    outputStream.write("\r\n".getBytes());
}