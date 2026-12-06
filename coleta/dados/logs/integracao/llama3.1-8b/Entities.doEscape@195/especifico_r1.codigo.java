private static void doEscape(String data, QuietAppendable accum, EscapeMode mode, Charset charset, int options) {
    final CoreCharset coreCharset = CoreCharset.byName(charset.name());
    final CharsetEncoder fallback = encoderFor(charset);
    final int length = data.length();

    int codePoint;
    boolean lastWasWhite = false;
    boolean reachedNonWhite = false;
    boolean skipped = false;
    for (int offset = 0; offset < length; offset += Character.charCount(codePoint)) {
        codePoint = data.codePointAt(offset);

        if ((options & Normalise) != 0) {
            if (StringUtil.isWhitespace(codePoint)) {
                if ((options & TrimLeading) != 0 && !reachedNonWhite) continue;
                if (lastWasWhite) continue;
                if ((options & TrimTrailing) != 0) {
                    skipped = true;
                    continue;
                }
                accum.append(' ');
                lastWasWhite = true;
                continue;
            } else {
                lastWasWhite = false;
                reachedNonWhite = true;
                if (skipped) {
                    accum.append(' '); // wasn't the end, so need to place a normalized space
                    skipped = false;
                }
            }
        }
        appendEscaped(codePoint, accum, options, mode, coreCharset, fallback);
    }
}

private static void handleWhitespace(QuietAppendable accum, int options, boolean lastWasWhite, boolean reachedNonWhite, boolean skipped) {
    if ((options & Normalise) != 0) {
        if (StringUtil.isWhitespace(options)) {
            if ((options & TrimLeading) != 0 && !reachedNonWhite) {
                // skip leading whitespace
                return;
            }
            if (lastWasWhite) {
                // skip consecutive whitespace
                return;
            }
            if ((options & TrimTrailing) != 0) {
                // skip trailing whitespace
                skipped = true;
                return;
            }
            accum.append(' ');
            lastWasWhite = true;
        } else {
            lastWasWhite = false;
            reachedNonWhite = true;
            if (skipped) {
                accum.append(' '); // wasn't the end, so need to place a normalized space
                skipped = false;
            }
        }
    }
}

private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode, CoreCharset coreCharset, CharsetEncoder fallback) {
    if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT) {
        appendSimpleCharacter(codePoint, accum, options, escapeMode);
    } else {
        appendEncoded(codePoint, accum, options, escapeMode, coreCharset, fallback);
    }
}

private static void appendSimpleCharacter(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode) {
    switch (codePoint) {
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
            if ((options & ForAttribute) != 0) accum.append("&quot;");
            else accum.append((char) codePoint);
            break;
        case '\'':
            appendApos(accum, options, escapeMode);
            break;
        case 0x9:
        case 0xA:
        case 0xD:
            accum.append((char) codePoint);
            break;
        default:
            if (codePoint < 0x20 || !canEncode(coreCharset, codePoint, fallback)) {
                appendEncoded(codePoint, accum, options, escapeMode, coreCharset, fallback);
            } else {
                accum.append((char) codePoint);
            }
    }
}

private static void appendEncoded(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode, CoreCharset coreCharset, CharsetEncoder fallback) {
    final String name = escapeMode.nameForCodepoint(codePoint);
    if (!emptyName.equals(name)) // ok for identity check
        accum.append('&').append(name).append(';');
    else
        accum.append("&#x").append(Integer.toHexString(codePoint)).append(';');
}

private static boolean isValidXmlChar(int codePoint) {
    return (codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD || (codePoint >= 0x20 && codePoint <= 0xD7FF)
        || (codePoint >= 0xE000 && codePoint <= 0xFFFD) || (codePoint >= 0x10000 && codePoint <= 0x10FFFF));
}

private static void handleXmlEscape(QuietAppendable accum, EscapeMode escapeMode, int codePoint) {
    if (EscapeMode.xhtml == escapeMode && !isValidXmlChar(codePoint)) {
        return;
    }
    appendEscaped(codePoint, accum, 0, escapeMode, CoreCharset.byName("US-ASCII"), encoderFor(CoreCharset.fallback));
}

private static void doEscape(String data, QuietAppendable accum, EscapeMode mode, Charset charset, int options) {
    final CoreCharset coreCharset = CoreCharset.byName(charset.name());
    final CharsetEncoder fallback = encoderFor(charset);
    final int length = data.length();

    int codePoint;
    boolean lastWasWhite = false;
    boolean reachedNonWhite = false;
    boolean skipped = false;
    for (int offset = 0; offset < length; offset += Character.charCount(codePoint)) {
        codePoint = data.codePointAt(offset);

        handleWhitespace(accum, options, lastWasWhite, reachedNonWhite, skipped);

        handleXmlEscape(accum, mode, codePoint);

        if (!skipped) {
            if (canEncode(coreCharset, codePoint, fallback)) {
                char[] chars = charBuf.get();
                int len = Character.toChars(codePoint, chars, 0);
                accum.append(chars, 0, len);
            } else {
                appendEncoded(codePoint, accum, options, mode, coreCharset, fallback);
            }
        }

        lastWasWhite = false;
        reachedNonWhite = true;
        skipped = false;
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

private static void appendEncoded(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode, CoreCharset coreCharset, CharsetEncoder fallback) {
    final String name = escapeMode.nameForCodepoint(codePoint);
    if (!emptyName.equals(name)) // ok for identity check
        accum.append('&').append(name).append(';');
    else
        accum.append("&#x").append(Integer.toHexString(codePoint)).append(';');
}