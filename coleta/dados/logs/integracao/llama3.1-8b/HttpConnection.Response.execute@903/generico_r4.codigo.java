@Override
public Connection.Response execute() throws IOException {
    executeHelper(req);
    Validate.notNull(res);
    return res;
}

private void executeHelper(HttpConnection.Request req) throws IOException {
    try {
        res = Response.execute(req, null);
    } catch (IOException e) {
        res = Response.execute(req, res);
        throw e;
    }
}