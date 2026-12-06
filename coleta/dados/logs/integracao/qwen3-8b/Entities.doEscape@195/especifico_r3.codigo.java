package org.jsoup.nodes;

import org.jsoup.helper.DataUtil;
import org.jsoup.internal.QuietAppendable;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Document.OutputSettings;
import org.jsoup.parser.CharacterReader;
import org.jsoup.parser.Parser;

import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

import static org.jsoup.nodes.Entities.EscapeMode.base;
import static org.jsoup.nodes.Entities.EscapeMode.extended;

public class Entities {
    private static final int empty = -1;
    private static final String emptyName = "";
    static final int codepointRadix = 36;
    private static final char[] codeDelims = {',', ';'};
    private static final HashMap<String, String> multipoints = new HashMap<>();

    private static final int BaseCount = 106;
    private static final ArrayList<String> baseSorted = new ArrayList<>(BaseCount);

    public enum EscapeMode {
        xhtml(EntitiesData.xmlPoints, 4),
        base(EntitiesData.basePoints, 106),
        extended(EntitiesData.fullPoints, 2125);

        static {
            Collections.addAll(baseSorted, base.nameKeys);
            baseSorted.sort((a, b) -> b.length() - a.length());
        }

        private String[] nameKeys;
        private int[] codeVals;
        private int[] codeKeys;
        private String[] nameVals;

        EscapeMode(String file, int size) {
            load(this, file, size);
        }

        int codepointForName(final String name) {
            int index = Arrays.binarySearch(nameKeys, name);
            return index >= 0 ? codeVals[index] : empty;
        }

        String nameForCodepoint(final int codepoint) {
            final int index = Arrays.binarySearch(codeKeys, codepoint);
            if (index >= 0) {
                return (index < nameVals.length - 1 && codeKeys[index + 1] == codepoint)
                        ? nameVals[index + 1] : nameVals[index];
            }
            return emptyName;
        }
    }

    private Entities() {
    }

    public static boolean isNamedEntity(final String name) {
        return extended.codepointForName(name) != empty;
    }

    public static boolean isBaseNamedEntity(final String name) {
        return base.codepointForName(name) != empty;
    }

    public static String getByName(String name) {
        String val = multipoints.get(name);
        if (val != null)
            return val;
        int codepoint = extended.codepointForName(name);
        if (codepoint != empty)
            return new String(new int[]{codepoint}, 0, 1);
        return emptyName;
    }

    public static int codepointsForName(final String name, final int[] codepoints) {
        String val = multipoints.get(name);
        if (val != null) {
            codepoints[0] = val.codePointAt(0);
            codepoints[1] = val.codePointAt(1);
            return 2;
        }
        int codepoint = extended.codepointForName(name);
        if (codepoint != empty) {
            codepoints[0] = codepoint;
            return 1;
        }
        return 0;
    }

    public static String findPrefix(String input) {
        for (String name : baseSorted) {
            if (input.startsWith(name)) return name;
        }
        return emptyName;
    }

    public static String escape(String data, OutputSettings out) {
        return escapeString(data, out.escapeMode(), out.charset());
    }

    public static String escape(String data) {
        return escapeString(data, base, DataUtil.UTF_8);
    }

    private static String escapeString(String data, EscapeMode escapeMode, Charset charset) {
        if (data == null) return "";
        StringBuilder sb = StringUtil.borrowBuilder();
        doEscape(data, QuietAppendable.wrap(sb), escapeMode, charset, ForText | ForAttribute);
        return StringUtil.releaseBuilder(sb);
    }

    static void escape(QuietAppendable accum, String data, OutputSettings out, int options) {
        doEscape(data, accum, out.escapeMode(), out.charset(), options);
    }

    private static void doEscape(String data, QuietAppendable accum, EscapeMode mode, Charset charset, int options) {
        CoreCharset coreCharset = CoreCharset.byName(charset.name());
        CharsetEncoder fallback = encoderFor(charset);
        int length = data.length();

        int codePoint;
        boolean lastWasWhite = false;
        boolean reachedNonWhite = false;
        boolean skipped = false;

        for (int offset = 0; offset < length; offset += Character.charCount(codePoint)) {
            codePoint = data.codePointAt(offset);
            processWhitespace(codePoint, options, accum, lastWasWhite, reachedNonWhite, skipped, coreCharset, fallback, mode);
        }
    }

    private static void processWhitespace(int codePoint, int options, QuietAppendable accum, boolean lastWasWhite,
                                          boolean reachedNonWhite, boolean skipped, CoreCharset coreCharset,
                                          CharsetEncoder fallback, EscapeMode mode) {
        if ((options & Normalise) != 0) {
            if (StringUtil.isWhitespace(codePoint)) {
                if ((options & TrimLeading) != 0 && !reachedNonWhite) {
                    return;
                }
                if (lastWasWhite) {
                    return;
                }
                if ((options & TrimTrailing) != 0) {
                    skipped = true;
                    return;
                }
                accum.append(' ');
                lastWasWhite = true;
                return;
            } else {
                lastWasWhite = false;
                reachedNonWhite = true;
                if (skipped) {
                    accum.append(' ');
                    skipped = false;
                }
            }
        }
        appendEscaped(codePoint, accum, options, mode, coreCharset, fallback);
    }

    private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
                                      CoreCharset coreCharset, CharsetEncoder fallback) {
        if (EscapeMode.xhtml == escapeMode && !isValidXmlChar(codePoint)) {
            return;
        }

        char c = (char) codePoint;
        if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT) {
            handleAsciiCharacter(c, accum, options, escapeMode, coreCharset, fallback);
        } else {
            handleSupplementaryCodePoint(codePoint, accum, coreCharset, fallback, escapeMode);
        }
    }

    private static void handleAsciiCharacter(char c, QuietAppendable accum, int options, EscapeMode escapeMode,
                                             CoreCharset coreCharset, CharsetEncoder fallback) {
        switch (c) {
            case '&':
                accum.append("&amp;");
                break;
            case 0xA0:
                appendNbsp(accum, escapeMode);
                break;
            case '<':
                accum.append("&lt;");
                break;
            case '>':
                accum.append("&gt;");
                break;
            case '"':
                if ((options & ForAttribute) != 0) {
                    accum.append("&quot;");
                } else {
                    accum.append(c);
                }
                break;
            case '\'':
                appendApos(accum, options, escapeMode);
                break;
            case 0x9:
            case 0xA:
            case 0xD:
                accum.append(c);
                break;
            default:
                if (c < 0x20 || !canEncode(coreCharset, codePoint, fallback)) {
                    appendEncoded(accum, escapeMode, codePoint);
                } else {
                    accum.append(c);
                }
        }
    }

    private static void handleSupplementaryCodePoint(int codePoint, QuietAppendable accum,
                                                    CoreCharset coreCharset, CharsetEncoder fallback, EscapeMode escapeMode) {
        if (canEncode(coreCharset, codePoint, fallback)) {
            char[] chars = charBuf.get();
            int len = Character.toChars(codePoint, chars, 0);
            accum.append(chars, 0, len);
        } else {
            appendEncoded(accum, escapeMode, codePoint);
        }
    }

    private static void appendNbsp(QuietAppendable accum, EscapeMode escapeMode) {
        if (escapeMode != EscapeMode.xhtml) {
            accum.append("&nbsp;");
        } else {
            accum.append("&#xa0;");
        }
    }

    private static void appendApos(QuietAppendable accum, int options, EscapeMode escapeMode) {
        if ((options & ForAttribute) != 0 && (options & ForText) != 0) {
            if (escapeMode == EscapeMode.xhtml) {
                accum.append("&#x27;");
            } else {
                accum.append("&apos;");
            }
        } else {
            accum.append('\'');
        }
    }

    private static void appendEncoded(QuietAppendable accum, EscapeMode escapeMode, int codePoint) {
        final String name = escapeMode.nameForCodepoint(codePoint);
        if (!emptyName.equals(name)) {
            accum.append('&').append(name).append(';');
        } else {
            accum.append("&#x").append(Integer.toHexString(codePoint)).append(';');
        }
    }

    public static String unescape(String string) {
        return unescape(string, false);
    }

    static String unescape(String string, boolean strict) {
        return Parser.unescapeEntities(string, strict);
    }

    private static boolean canEncode(final CoreCharset charset, final int codePoint, final CharsetEncoder fallback) {
        switch (charset) {
            case ascii:
                return codePoint < 0x80;
            case utf:
                return codePoint <