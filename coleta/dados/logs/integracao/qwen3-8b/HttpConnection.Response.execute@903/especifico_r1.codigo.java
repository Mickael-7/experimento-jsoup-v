@Override
public Connection.Response execute() throws IOException {
    res = execute(req);
    return res;
}

private Connection.Response execute(HttpConnection.Request req) throws IOException {
    return executeWithRedirectHandling(req);
}

private Connection.Response executeWithRedirectHandling(HttpConnection.Request req) throws IOException {
    if (req.executing.tryLock()) {
        try {
            return handleRedirects(req);
        } finally {
            req.executing.unlock();
        }
    } else {
        throw new IllegalStateException("Multiple threads attempting to execute the same request concurrently.");
    }
}

private Connection.Response handleRedirects(HttpConnection.Request req) throws IOException {
    Response res = executeRequest(req);
    if (shouldRedirect(res, req)) {
        return handleRedirect(res, req);
    }
    return res;
}

private Connection.Response executeRequest(HttpConnection.Request req) throws IOException {
    RequestExecutor executor = RequestDispatch.get(req, null);
    Response res = executor.execute();
    return res;
}

private boolean shouldRedirect(Response res, HttpConnection.Request req) {
    return res.statusCode >= 300 && res.statusCode < 400 && req.followRedirects();
}

private Connection.Response handleRedirect(Response res, HttpConnection.Request req) throws IOException {
    Method nextMethod = redirectMethod(res.statusCode, req.method());
    if (nextMethod != null && res.hasHeader(LOCATION)) {
        return handleRedirectLocation(res, req, nextMethod);
    }
    throw new IOException("Redirect not handled properly.");
}

private Connection.Response handleRedirectLocation(Response res, HttpConnection.Request req, Method nextMethod) throws IOException {
    String location = res.header(LOCATION);
    if (location == null) {
        throw new IOException("Location header missing in redirect response.");
    }
    URL redir = StringUtil.resolve(req.url(), location);
    if (!sameOrigin(req.url(), redir)) {
        clearSensitiveHeaders(req);
        req.cookies().clear();
    }
    req.url(redir);
    req.method(nextMethod);
    req.data().clear();
    req.requestBody(null);
    for (String header : REDIRECT_CONTENT_HEADERS) {
        req.removeHeader(header);
    }
    return executeWithRedirectHandling(req);
}

private void clearSensitiveHeaders(HttpConnection.Request req) {
    req.removeHeader("Authorization");
    req.removeHeader("Cookie");
    req.removeHeader("Cookie2");
}

private static Method redirectMethod(int statusCode, Method method) {
    switch (statusCode) {
        case 301:
        case 302:
            return method == Method.POST ? Method.GET : method;
        case 303:
            return method == Method.HEAD ? Method.HEAD : Method.GET;
        case 307:
        case 308:
            return method;
        default:
            return null;
    }
}

private static boolean sameOrigin(URL first, URL second) {
    int firstPort = first.getPort() != -1 ? first.getPort() : first.getDefaultPort();
    int secondPort = second.getPort() != -1 ? second.getPort() : second.getDefaultPort();
    return first.getProtocol().equalsIgnoreCase(second.getProtocol())
        && first.getHost().equalsIgnoreCase(second.getHost())
        && firstPort == secondPort;
}