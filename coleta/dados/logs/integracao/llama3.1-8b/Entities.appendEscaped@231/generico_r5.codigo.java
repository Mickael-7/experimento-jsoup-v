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

private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
    CoreCharset coreCharset, CharsetEncoder fallback) {
    if (EscapeMode.xhtml == escapeMode && !isValidXmlChar(codePoint)) {
        return;
    }

    if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT) {
        appendCharacter(codePoint, accum, escapeMode);
    } else {
        appendSurrogatePair(codePoint, accum, fallback);
    }
}

private static void appendCharacter(int codePoint, QuietAppendable accum, EscapeMode escapeMode) {
    final char c = (char) codePoint;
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
            if ((options & ForAttribute) != 0) accum.append("&quot;");
            else accum.append(c);
            break;
        case '\'':
            appendApos(accum, options, escapeMode);
            break;
        // we escape ascii control <x20 (other than tab, line-feed, carriage return) for XML compliance (required) and HTML ease of reading (not required) - https://www.w3.org/TR/xml/#charsets
        case 0x9:
        case 0xA:
        case 0xD:
            accum.append(c);
            break;
        default:
            if (c < 0x20 || !canEncode(coreCharset, codePoint, fallback)) appendEncoded(accum, escapeMode, codePoint);
            else accum.append(c);
    }
}

private static void appendSurrogatePair(int codePoint, QuietAppendable accum, CharsetEncoder fallback) {
    if (canEncode(coreCharset, codePoint, fallback)) {
        // reads into charBuf - we go through these steps to avoid GC objects as much as possible (would be a new String and a new char[2] for each character)
        char[] chars = charBuf.get();
        int len = Character.toChars(codePoint, chars, 0);
        accum.append(chars, 0, len);
    } else {
        appendEncoded(accum, escapeMode, codePoint);
    }
}

private static void appendEncoded(QuietAppendable accum, EscapeMode escapeMode, int codePoint) {
    final String name = escapeMode.nameForCodepoint(codePoint);
    if (!emptyName.equals(name)) // ok for identity check
        accum.append('&').append(name).append(';');
    else
        accum.append("&#x").append(Integer.toHexString(codePoint)).append(';');
}

private static void appendNbsp(QuietAppendable accum, EscapeMode escapeMode) {
    if (escapeMode != EscapeMode.xhtml) accum.append("&nbsp;");
    else accum.append("&#xa0;");
}

private static void appendApos(QuietAppendable accum, int options, EscapeMode escapeMode) {
    if ((options & ForAttribute) != 0 && (options & ForText) != 0) {
        if (escapeMode == EscapeMode.xhtml) accum.append("&#x27;");
        else accum.append("&apos;");
    } else {
        accum.append('\'');
    }
}