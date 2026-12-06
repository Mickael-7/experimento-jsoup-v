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
    // ... (rest of the class remains unchanged except for the refactored method)

    private static boolean looksLikeUtf8(byte[] input) {
        return detectUtf8Bom(input) || detectUtf8ContinuationBytes(input);
    }

    private static boolean detectUtf8Bom(byte[] input) {
        if (input.length >= 3) {
            return (input[0] & 0xFF) == 0xEF && (input[1] & 0xFF) == 0xBB && (input[2] & 0xFF) == 0xBF;
        }
        return false;
    }

    private static boolean detectUtf8ContinuationBytes(byte[] input) {
        int i = 0;
        boolean foundNonAscii = false;
        int end;

        while (i < input.length) {
            int o = input[i];
            if ((o & 0x80) == 0) {
                i++;
                continue;
            }
            foundNonAscii = true;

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
}