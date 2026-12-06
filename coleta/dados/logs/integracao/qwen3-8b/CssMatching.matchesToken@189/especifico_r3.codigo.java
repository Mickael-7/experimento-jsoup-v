package org.jsoup.internal;

import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.parser.HtmlTreeBuilder;
import org.jsoup.parser.Parser;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;

public final class CssMatching {
    // ... rest of the class remains unchanged ...

    public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
        if (tokens == null || value == null) return false;

        int len = tokens.length();
        int wantLen = value.length();

        if (wantLen == 0 || len < wantLen) return false;

        if (len == wantLen) {
            return checkSingleToken(tokens, value, tokenCase);
        }

        boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
        int i = 0;

        while (i < len) {
            i = skipWhitespace(tokens, i);
            if (i == len) return false;

            int start = i;
            i = findWhitespace(tokens, start);

            if (i - start == wantLen) {
                boolean matches = tokenCase == TokenCase.AsciiInsensitive
                        ? matchesAsciiRegion(tokens, start, value)
                        : tokens.regionMatches(unicodeInsensitive, start, value, 0, wantLen);

                if (matches) return true;
            }
        }

        return false;
    }

    private static boolean checkSingleToken(String tokens, String value, TokenCase tokenCase) {
        for (int i = 0; i < value.length(); i++) {
            if (StringUtil.isWhitespace(value.charAt(i))) return false;
        }

        if (tokenCase == TokenCase.Sensitive) return value.equals(tokens);
        if (tokenCase == TokenCase.UnicodeInsensitive) return value.equalsIgnoreCase(tokens);
        return matchesAsciiRegion(tokens, 0, value);
    }

    private static int skipWhitespace(String tokens, int start) {
        while (start < tokens.length() && StringUtil.isWhitespace(tokens.charAt(start))) {
            start++;
        }
        return start;
    }

    private static int findWhitespace(String tokens, int start) {
        while (start < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(start))) {
            start++;
        }
        return start;
    }

    private static boolean matchesAsciiRegion(String tokens, int start, String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}