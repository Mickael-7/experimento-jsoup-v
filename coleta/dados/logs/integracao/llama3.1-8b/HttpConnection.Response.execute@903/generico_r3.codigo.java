public class HttpConnection implements Connection {

    // ...

    @Override
    public Connection.Response execute() throws IOException {
        return Response.execute(this.request());
    }

    // ...

    private static class RequestExecutor {
        // ...
    }

    private static RequestExecutor getExecutor(HttpConnection.Request req) {
        return RequestExecutorFactory.getExecutor(req);
    }

    private static class RequestExecutorFactory {
        public static RequestExecutor getExecutor(HttpConnection.Request req) {
            // ...
        }
    }

    private static class RequestExecutor {
        // ...

        public Connection.Response execute() throws IOException {
            // ...
        }

        public void safeClose() {
            // ...
        }
    }
}

public class Response extends HttpConnection.Base<Connection.Response> implements Connection.Response {
    // ...

    static Response execute(HttpConnection.Request req) throws IOException {
        // ...

        RequestExecutor executor = getExecutor(req);
        Response res = null;
        try {
            res = executor.execute();

            // ...
        } catch (IOException e) {
            // ...
        } finally {
            // ...
        }

        // ...
    }

    // ...

    public static class RequestExecutor {
        // ...

        public Connection.Response execute() throws IOException {
            // ...
        }

        public void safeClose() {
            // ...
        }
    }

    public static class RequestExecutorFactory {
        public static RequestExecutor getExecutor(HttpConnection.Request req) {
            // ...
        }
    }
}

public class KeyVal implements Connection.KeyVal {
    // ...

    public static KeyVal create(String key, String value) {
        return new KeyVal(key, value);
    }

    public static KeyVal create(String key, String filename, InputStream stream) {
        return new KeyVal(key, filename)
            .inputStream(stream);
    }

    // ...

    public static class KeyVal {
        // ...

        public static KeyVal create(String key, String value) {
            return new KeyVal(key, value);
        }

        public static KeyVal create(String key, String filename, InputStream stream) {
            return new KeyVal(key, filename)
                .inputStream(stream);
        }

        private KeyVal(String key, String value) {
            // ...
        }

        // ...
    }
}

public class DataUtil {
    // ...

    public static ControllableInputStream wrap(InputStream stream, int max) {
        return new ControllableInputStream(stream, max);
    }

    public static ControllableInputStream wrap(InputStream stream, int max, int timeout) {
        return new ControllableInputStream(stream, max, timeout);
    }

    // ...

    public static class ControllableInputStream {
        // ...

        public void timeout(long startTime, int timeout) {
            // ...
        }

        // ...
    }
}

public class CookieManager {
    // ...

    public CookieStore getCookieStore() {
        return cookieStore;
    }

    // ...
}

public class CookieStore {
    // ...

    public void add(Cookie cookie) {
        // ...
    }

    public void remove(String name) {
        // ...
    }

    public void clear() {
        // ...
    }
}

public class CookieUtil {
    // ...

    public static void storeCookies(HttpConnection.Request request, Response response, URL url, Map<String, List<String>> headers) {
        // ...
    }

    // ...
}

public class AuthenticationHandler {
    // ...

    public static void remove() {
        // ...
    }

    // ...
}

public class RequestAuthenticator {
    // ...

    public boolean authenticate(HttpConnection.Request request) {
        // ...
    }

    // ...
}

public class RequestDispatch {
    // ...

    public static RequestExecutor get(HttpConnection.Request request, @Nullable Response previousResponse) {
        // ...
    }

    // ...
}

public class Parser {
    // ...

    public Document parse(InputStream stream, String charset, String baseUri) throws IOException {
        // ...
    }

    // ...
}

public class StreamParser {
    // ...

    public void parse(BufferedReader reader, String baseUri) throws IOException {
        // ...
    }

    // ...
}