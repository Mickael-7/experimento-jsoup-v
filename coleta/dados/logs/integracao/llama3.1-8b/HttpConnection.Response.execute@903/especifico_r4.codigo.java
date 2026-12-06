private Response executeRequest(HttpConnection.Request request) {
    executeRequestInternal(request);
    return response();
}

private void executeRequestInternal(HttpConnection.Request request) throws IOException {
    if (!request.executing.tryLock()) {
        throw new IllegalStateException("Multiple threads were detected trying to execute the same request concurrently. Make sure to use Connection#newRequest() and do not share an executing request between threads.");
    }
    RequestExecutor executor = RequestDispatch.get(request, null);
    Response res = executor.execute();
    res.prepareResponse(executor.responseHeaders(), null);
    res.executed = true;
    request.executing.unlock();
}

private void processResponseHeaders(Map<String, List<String>> resHeaders) {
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

private String fixHeaderEncoding(String val) {
    if (val == null) {
        return val;
    }
    // If we can't encode the string as 8859, then it couldn't have been decoded as 8859
    if (!StandardCharsets.ISO_8859_1.newEncoder().canEncode(val)) {
        return val;
    }
    byte[] bytes = val.getBytes(ISO_8859_1);
    if (looksLikeUtf8(bytes)) {
        return new String(bytes, UTF_8);
    } else {
        return val;
    }
}

private boolean looksLikeUtf8(byte[] input) {
    int i = 0;
    // BOM:
    if (input.length >= 3
            && (input[0] & 0xFF) == 0xEF
            && (input[1] & 0xFF) == 0xBB
            && (input[2] & 0xFF) == 0xBF) {
        i = 3;
    }

    int end;
    boolean foundNonAscii = false;
    for (int j = input.length; i < j; ++i) {
        int o = input[i];
        if ((o & 0x80) == 0) {
            continue; // ASCII
        }
        foundNonAscii = true;

        // UTF-8 leading:
        if ((o & 0xE0) == 0xC0) {
            end = i + 1;
        } else if ((o & 0xF0) == 0xE0) {
            end = i + 2;
        } else if ((o & 0xF8) == 0xF0) {
            end = i + 3;
        } else {
            return false;
        }

        if (end >= input.length) {
            return false;
        }

        while (i < end) {
            i++;
            o = input[i];
            if ((o & 0xC0) != 0x80) {
                return false;
            }
        }
    }
    return foundNonAscii;
}

private Response execute(HttpConnection.Request request, Response response) throws IOException {
    executeRequest(request);
    return response;
}

private void prepareResponse(Response response, Map<String, List<String>> resHeaders) {
    response.prepareResponse(resHeaders, null);
}

private void safeClose(Response response) {
    if (response.bodyStream != null) {
        try {
            response.bodyStream.close();
        } catch (IOException e) {
            // no-op
        } finally {
            response.bodyStream = null;
        }
    }
}