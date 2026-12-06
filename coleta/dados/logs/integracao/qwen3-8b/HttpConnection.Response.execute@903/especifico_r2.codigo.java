package org.jsoup.helper;

import org.jsoup.Connection;
import org.jsoup.HttpStatusException;
import org.jsoup.Progress;
import org.jsoup.UnsupportedMimeTypeException;
import org.jsoup.internal.ControllableInputStream;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Document;
import org.jsoup.parser.Parser;
import org.jsoup.parser.StreamParser;
import org.jspecify.annotations.Nullable;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.net.CookieManager;
import java.net.CookieStore;
import java.net.InetSocketAddress;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

import static org.jsoup.Connection.Method.HEAD;
import static org.jsoup.helper.DataUtil.UTF_8;
import static org.jsoup.internal.Normalizer.lowerCase;
import static org.jsoup.internal.SharedConstants.DefaultBufferSize;

public class HttpConnection implements Connection {
    // ... (rest of the class remains unchanged, only the execute method is refactored)

    @Override
    public Connection.Response execute() throws IOException {
        res = Response.execute(req);
        return res;
    }

    // Refactored method with extracted functions and guard clauses
    private void execute(HttpConnection.Request req, Response res) throws IOException {
        validateRequest(req);
        prepareRequest(req);
        executeRequest(req, res);
        handleRedirects(req, res);
        handleContent(req, res);
        handleStream(req, res);
    }

    private void validateRequest(HttpConnection.Request req) {
        if (req == null) {
            throw new IllegalArgumentException("Request must be specified before executing.");
        }
        if (!req.url().equals(HttpConnection.Base.UnsetUrl)) {
            req.url().getProtocol();
        }
        if (req.method().hasBody()) {
            if (req.body != null) {
                validateBody(req);
            }
        }
    }

    private void validateBody(HttpConnection.Request req) {
        if (req.body instanceof InputStream) {
            if (req.data().size() > 0) {
                throw new IllegalArgumentException("Cannot set request body and data for HTTP method " + req.method());
            }
        }
    }

    private void prepareRequest(HttpConnection.Request req) {
        if (!req.data().isEmpty() && (!req.method().hasBody() || req.body != null)) {
            serialiseRequestUrl(req);
        } else if (req.method().hasBody()) {
            setOutputContentType(req);
        }
    }

    private void executeRequest(HttpConnection.Request req, Response res) throws IOException {
        long startTime = System.nanoTime();
        RequestExecutor executor = RequestDispatch.get(req, res);
        res = executor.execute();

        Method nextMethod = redirectMethod(res.statusCode, req.method());
        if (nextMethod != null && res.hasHeader("Location") && req.followRedirects()) {
            if (nextMethod == req.method() && (req.body instanceof InputStream || needsMultipart(req))) {
                throw new IOException("Cannot follow redirect with a streamed request body; disable followRedirects and resend with a fresh stream");
            }

            if (nextMethod != req.method()) {
                req.method(nextMethod);
                req.data().clear();
                req.requestBody(null);
                for (String header : REDIRECT_CONTENT_HEADERS) {
                    req.removeHeader(header);
                }
            }

            String location = res.header("Location");
            Validate.notNull(location);
            URL redir = StringUtil.resolve(req.url(), location);
            if (!sameOrigin(req.url(), redir)) {
                req.removeHeader("Authorization");
                req.removeHeader("Cookie");
                req.removeHeader("Cookie2");
                req.cookies().clear();
            }
            req.url(redir);

            return execute(req, res);
        }

        if ((res.statusCode < 200 || res.statusCode >= 400) && !req.ignoreHttpErrors()) {
            throw new HttpStatusException("HTTP error fetching URL", res.statusCode, req.url().toString());
        }
    }

    private void handleRedirects(HttpConnection.Request req, Response res) {
        if (res != null) {
            res.executed = true;
        }
    }

    private void handleContent(HttpConnection.Request req, Response res) {
        String contentType = res.contentType();
        boolean isText = contentType != null && contentType.regionMatches(true, 0, "text/", 0, 5);
        boolean isXml = contentType != null && xmlContentTypeRxp.matcher(contentType).matches();

        if (contentType != null && !req.ignoreContentType() && !isText && !isXml) {
            throw new UnsupportedMimeTypeException("Unhandled content type. Must be a text or XML media type", contentType, req.url().toString());
        }

        if (isXml && !req.parserDefined) {
            req.parser(Parser.xmlParser());
        }

        res.charset = DataUtil.getCharsetFromContentType(res.contentType);
    }

    private void handleStream(HttpConnection.Request req, Response res) {
        if (res.contentLength != 0 && req.method() != HEAD) {
            InputStream stream = executor.responseBody();
            if (res.hasHeaderWithValue("Content-Encoding", "gzip")) {
                stream = new GZIPInputStream(stream);
            } else if (res.hasHeaderWithValue("Content-Encoding", "deflate")) {
                stream = new InflaterInputStream(stream, new Inflater(true));
            }

            res.bodyStream = ControllableInputStream.wrap(
                stream, DefaultBufferSize, req.maxBodySize())
                .timeout(startTime, req.timeout());

            if (req.responseProgress != null) {
                res.bodyStream.onProgress(res.contentLength, req.responseProgress, res);
            }
        } else {
            res.byteData = DataUtil.emptyByteBuffer();
        }
    }

    // Helper methods
    private static void serialiseRequestUrl(Connection.Request req) throws IOException {
        UrlBuilder in = new UrlBuilder(req.url());

        for (Connection.KeyVal keyVal : req.data()) {
            Validate.isFalse(keyVal.hasInputStream(), "InputStream data not supported in URL query string.");
            in.appendKeyVal(keyVal);
        }
        req.url(in.build());
        req.data().clear();
    }

    private static void setOutputContentType(final HttpConnection.Request req) {
        final String contentType = req.header("Content-Type");
        String bound = contentType != null && contentType.contains("multipart/form-data") ? req.mimeBoundary : null;
        if (contentType != null) {
            if (contentType.contains("multipart/form-data") && !contentType.contains("boundary")) {
                bound = DataUtil.mimeBoundary();
                req.header("Content-Type", "multipart/form-data; boundary=" + bound);
            }
        } else if (needsMultipart(req)) {
            bound = DataUtil.mimeBoundary();
            req.header("Content-Type", "multipart/form-data; boundary=" + bound);
        } else {
            req.header("Content-Type", "application/x-www-form-urlencoded; charset=" + req.postDataCharset());
        }
        req.mimeBoundary = bound;
    }

    private static boolean needsMultipart(Connection.Request req) {
        for (Connection.KeyVal keyVal : req.data()) {
            if (keyVal.hasInputStream()) {
                return true;
            }
        }
        return false;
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
}