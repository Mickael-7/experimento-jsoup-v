@Override
public Connection.Response execute() throws IOException {
    return executeInternal(req);
}

private Connection.Response executeInternal(HttpConnection.Request request) throws IOException {
    if (request.executing.tryLock()) {
        throw new IllegalStateException("Multiple threads were detected trying to execute the same request concurrently. Make sure to use Connection#newRequest() and do not share an executing request between threads.");
    }

    try {
        return executeRequest(request);
    } finally {
        request.executing.unlock();
    }
}

private Connection.Response executeRequest(HttpConnection.Request request) throws IOException {
    return Response.execute(request, null);
}