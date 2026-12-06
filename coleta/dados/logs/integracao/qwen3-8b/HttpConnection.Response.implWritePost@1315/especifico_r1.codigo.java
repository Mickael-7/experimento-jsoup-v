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
    // ... (rest of the class remains unchanged except the refactored method and new helper methods)

    private static void writePost(final HttpConnection.Request req, final OutputStream outputStream) throws IOException {
        try (OutputStreamWriter osw = new OutputStreamWriter(outputStream, req.postDataCharset());
             BufferedWriter w = new BufferedWriter(osw)) {
            implWritePost(req, w, outputStream);
        }
    }

    private static void implWritePost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
        if (needsMultipart(req)) {
            writeMultipartPost(req, w, outputStream);
        } else if (req.body != null) {
            writeBodyPost(req, w, outputStream);
        } else {
            writeFormDataPost(req, w);
        }
    }

    private static void writeMultipartPost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
        final Collection<Connection.KeyVal> data = req.data();
        final String boundary = req.mimeBoundary;

        for (Connection.KeyVal keyVal : data) {
            writeMultipartPart(w, boundary, keyVal);
        }
        writeMultipartEnd(w, boundary);
    }

    private static void writeMultipartPart(final BufferedWriter w, final String boundary, final Connection.KeyVal keyVal) throws IOException {
        w.write("--");
        w.write(boundary);
        w.write("\r\n");
        w.write("Content-Disposition: form-data; name=\"");
        w.write(encodeMimeName(keyVal.key()));
        w.write("\"");

        if (keyVal.hasInputStream()) {
            w.write("; filename=\"");
            w.write(encodeMimeName(keyVal.value()));
            w.write("\"\r\nContent-Type: ");
            String contentType = keyVal.contentType();
            if (contentType != null) {
                validateMimeContentType(contentType);
            }
            w.write(contentType != null ? contentType : DefaultUploadType);
            w.write("\r\n\r\n");
            w.flush();
            DataUtil.crossStreams(keyVal.inputStream(), outputStream);
            outputStream.flush();
        } else {
            w.write("\r\n\r\n");
            w.write(keyVal.value());
        }
        w.write("\r\n");
    }

    private static void writeMultipartEnd(final BufferedWriter w, final String boundary) throws IOException {
        w.write("--");
        w.write(boundary);
        w.write("--");
    }

    private static void writeBodyPost(final HttpConnection.Request req, final BufferedWriter w, final OutputStream outputStream) throws IOException {
        if (req.body instanceof String) {
            w.write((String) req.body);
        } else if (req.body instanceof InputStream) {
            DataUtil.crossStreams((InputStream) req.body, outputStream);
            outputStream.flush();
        } else {
            throw new IllegalStateException("Unsupported body type");
        }
    }

    private static void writeFormDataPost(final HttpConnection.Request req, final BufferedWriter w) throws IOException {
        boolean first = true;
        for (Connection.KeyVal keyVal : req.data()) {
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

    private static String encodeMimeName(String val) {
        return val.replace("\"", "%22").replace("\r", "%0D").replace("\n", "%0A");
    }

    private static void validateMimeContentType(String contentType) {
        Validate.notEmptyParam(contentType, "contentType");
        Validate.isFalse(contentType.indexOf('\r') != -1 || contentType.indexOf('\n') != -1,
            "The 'contentType' parameter must not contain CR or LF.");
    }

    private static boolean needsMultipart(Connection.Request req) {
        for (Connection.KeyVal keyVal : req.data()) {
            if (keyVal.hasInputStream()) {
                return true;
            }
        }
        return false;
    }
}