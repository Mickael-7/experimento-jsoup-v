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
    private static final String[] InsensitiveAttributes = {
        "accept", "accept-charset", "align", "alink", "axis", "bgcolor", "charset", "checked", "clear", "codetype",
        "color",
        "compact", "declare", "defer", "dir", "direction", "disabled", "enctype", "face", "frame", "hreflang",
        "http-equiv",
        "lang", "language", "link", "media", "method", "multiple", "nohref", "noresize", "noshade", "nowrap",
        "readonly",
        "rel", "rev", "rules", "scope", "scrolling",
        "selected", "shape", "target", "text", "type", "valign", "valuetype", "vlink"
    };

    private CssMatching() {
    }

    private static final ThreadLocal<@Nullable DocumentLookup> CurrentDocument = new ThreadLocal<>();

    public static <T> Predicate<T> withDocument(Node context, Predicate<T> predicate) {
        AtomicReference<@Nullable DocumentLookup> lookup = new AtomicReference<>();
        return candidate -> {
            DocumentLookup active = lookup.get();
            if (active == null) {
                lookup.compareAndSet(null, new DocumentLookup(context, context.ownerDocument()));
                active = lookup.get();
            }
            DocumentLookup previous = CurrentDocument.get();
            CurrentDocument.set(active);
            try {
                return predicate.test(candidate);
            } finally {
                CurrentDocument.set(previous);
            }
        };
    }

    private static @Nullable Document document(Node context) {
        DocumentLookup lookup = CurrentDocument.get();
        return lookup != null && lookup.context == context ? lookup.document : context.ownerDocument();
    }

    private static final class DocumentLookup {
        final Node context;
        final @Nullable Document document;

        DocumentLookup(Node context, @Nullable Document document) {
            this.context = context;
            this.document = document;
        }
    }

    public static boolean isHtmlElement(Node context, Node node) {
        if (!(node instanceof Element) || !((Element) node).tag().namespace().equals(Parser.NamespaceHtml))
            return false;
        Document doc = document(context);
        return doc == null || doc.parser().getTreeBuilder() instanceof HtmlTreeBuilder;
    }

    public static boolean isQuirksMode(Node node) {
        Document doc = document(node);
        return doc != null && doc.quirksMode() == Document.QuirksMode.quirks;
    }

    public enum CaseSensitivity {Default, Insensitive, Sensitive}

    public enum TokenCase {Sensitive, AsciiInsensitive, UnicodeInsensitive}

    public enum AttributeOperator {
        Equals("="), NotEquals("!="), StartsWith("^="), EndsWith("$="), Contains("*="),
        ContainsToken("~="), DashMatch("|=");

        public final String symbol;

        AttributeOperator(String symbol) {
            this.symbol = symbol;
        }
    }

    public static @Nullable String attributeValue(Node node, String key, boolean html) {
        String value = rawAttributeValue(node, key, html);
        if (!key.startsWith("abs:") || value != null && !value.isEmpty()) return value;
        String relative = rawAttributeValue(node, key.substring(4), html);
        if (relative == null) return value;
        String absolute = StringUtil.resolve(node.baseUri(), relative);
        return absolute.isEmpty() ? value : absolute;
    }

    private static @Nullable String rawAttributeValue(Node node, String key, boolean html) {
        if (node.attributesSize() == 0) return null;
        for (Attribute attr : node.attributes()) {
            boolean htmlName = html && attr.namespace().isEmpty();
            if (htmlName ? equalsIgnoreAsciiCase(attr.getKey(), key) : attr.getKey().equals(key))
                return attr.getValue();
        }
        return null;
    }

    public static boolean isCaseInsensitiveAttribute(String key) {
        return StringUtil.inSorted(asciiLowerCase(key), InsensitiveAttributes);
    }

    public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator,
                                               boolean ignoreCase) {
        return matchAttributeValue(actual, value, operator, ignoreCase);
    }

    private static boolean matchAttributeValue(@Nullable String actual, String value, AttributeOperator operator,
                                              boolean ignoreCase) {
        if (operator == AttributeOperator.NotEquals) {
            return !matchAttributeValue(actual, value, AttributeOperator.Equals, ignoreCase);
        }
        if (actual == null) {
            return false;
        }
        if (ignoreCase) {
            actual = asciiLowerCase(actual);
            value = asciiLowerCase(value);
        }
        return matchAttributeValueByOperator(actual, value, operator);
    }

    private static boolean matchAttributeValueByOperator(String actual, String value, AttributeOperator operator) {
        switch (operator) {
            case Equals:
                return actual.equals(value);
            case StartsWith:
                return !value.isEmpty() && actual.startsWith(value);
            case EndsWith:
                return !value.isEmpty() && actual.endsWith(value);
            case Contains:
                return !value.isEmpty() && actual.contains(value);
            case DashMatch:
                return actual.equals(value) || actual.startsWith(value + "-");
            case ContainsToken:
                return matchToken(actual, value, TokenCase.Sensitive);
            default:
                throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        }
    }

    public static boolean matchToken(String tokens, String value, TokenCase tokenCase) {
        if (value.isEmpty()) {
            return false;
        }
        int len = tokens.length();
        int wantLen = value.length();
        if (len < wantLen) {
            return false;
        }
        if (len == wantLen) {
            return matchExactToken(tokens, value, tokenCase);
        }
        return matchTokenWithWhitespace(tokens, value, tokenCase);
    }

    private static boolean matchExactToken(String tokens, String value, TokenCase tokenCase) {
        for (int i = 0; i < value.length(); i++) {
            if (StringUtil.isWhitespace(value.charAt(i))) {
                return false;
            }
        }
        if (tokenCase == TokenCase.Sensitive) {
            return value.equals(tokens);
        }
        if (tokenCase == TokenCase.UnicodeInsensitive) {
            return value.equalsIgnoreCase(tokens);
        }
        return matchAsciiRegion(tokens, 0, value);
    }

    private static boolean matchTokenWithWhitespace(String tokens, String value, TokenCase tokenCase) {
        boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
        int len = tokens.length();
        int wantLen = value.length();
        int i = 0;
        while (i < len) {
            i = skipWhitespace(tokens, i);
            if (i == len) {
                return false;
            }
            int start = i;
            i = skipNonWhitespace(tokens, i);
            if (i - start == wantLen) {
                if (tokenCase == TokenCase.AsciiInsensitive) {
                    return matchAsciiRegion(tokens, start, value);
                }
                return tokens.regionMatches(unicodeInsensitive, start, value, 0, wantLen);
            }
        }
        return false;
    }

    private static int skipWhitespace(String tokens, int start) {
        int i = start;
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }
        return i;
    }

    private static int skipNonWhitespace(String tokens, int start) {
        int i = start;
        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }
        return i;
    }

    private static boolean matchAsciiRegion(String tokens, int start, String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasClass(Element element, String name) {
        return hasClass(element, element, name);
    }

    public static boolean hasClass(Node context, Element element, String name) {
        if (element.attributesSize() == 0 || name.isEmpty()) {
            return false;
        }
        String classes = isHtmlElement(context, element) ?
                element.attributes().getIgnoreCase("class") : element.attributes().get("class");
        return matchToken(classes, name, isQuirksMode(context) ? TokenCase.AsciiInsensitive : TokenCase.Sensitive);
    }

    public static boolean sameType(Node first, Element second) {
        if (!(first instanceof Element)) {
            return false;
        }
        Element element = (Element) first;
        return element.tag().namespace().equals(second.tag().namespace()) && element.tag().localName().equals(second.tag().localName());
    }
}