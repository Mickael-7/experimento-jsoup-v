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
            appendNormalised(codePoint, accum, options, lastWasWhite, reachedNonWhite, skipped);
        } else {
            appendEscaped(codePoint, accum, options, mode, coreCharset, fallback);
        }
    }
}

private static void appendNormalised(int codePoint, QuietAppendable accum, int options, boolean lastWasWhite, boolean reachedNonWhite, boolean skipped) {
    if (StringUtil.isWhitespace(codePoint)) {
        if ((options & TrimLeading) != 0 && !reachedNonWhite) return;
        if (lastWasWhite) return;
        if ((options & TrimTrailing) != 0) {
            appendSkipped(accum, options, lastWasWhite);
            return;
        }
        accum.append(' ');
        lastWasWhite = true;
        return;
    } else {
        lastWasWhite = false;
        reachedNonWhite = true;
        if (skipped) {
            appendSkipped(accum, options, lastWasWhite);
            return;
        }
    }
    appendEscaped(codePoint, accum, options, EscapeMode.base, CoreCharset.utf, null);
}

private static void appendSkipped(QuietAppendable accum, int options, boolean lastWasWhite) {
    if (lastWasWhite) accum.append(' ');
    else if ((options & TrimLeading) != 0) accum.append(' ');
    else if ((options & TrimTrailing) != 0) return;
}

private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
        CoreCharset coreCharset, CharsetEncoder fallback) {
    // specific character range for xml 1.0; drop (not encode) if so
    if (EscapeMode.xhtml == escapeMode && !isValidXmlChar(codePoint)) {
        return;
    }

    // surrogate pairs, split implementation for efficiency on single char common case (saves creating strings, char[]):
    final char c = (char) codePoint;
    if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT) {
        // html specific and required escapes:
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
                // special case for the Entities.escape(string) method when we are maximally escaping. Otherwise, because we output attributes in "", there's no need to escape.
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
    } else {
        if (canEncode(coreCharset, codePoint, fallback)) {
            // reads into charBuf - we go through these steps to avoid GC objects as much as possible (would be a new String and a new char[2] for each character)
            char[] chars = charBuf.get();
            int len = Character.toChars(codePoint, chars, 0);
            accum.append(chars, 0, len);
        } else {
            appendEncoded(accum, escapeMode, codePoint);
        }
    }
}

private static void appendEncoded(QuietAppendable accum, EscapeMode escapeMode, int codePoint) {
    final String name = escapeMode.nameForCodepoint(codePoint);
    if (!emptyName.equals(name)) // ok for identity check
        accum.append('&').append(name).append(';');
    else
        accum.append("&#x").append(Integer.toHexString(codePoint)).append(';');
}

private static void appendNormalised(int codePoint, QuietAppendable accum, int options, boolean lastWasWhite, boolean reachedNonWhite, boolean skipped) {
    if (StringUtil.isWhitespace(codePoint)) {
        if ((options & TrimLeading) != 0 && !reachedNonWhite) return;
        if (lastWasWhite) return;
        if ((options & TrimTrailing) != 0) {
            appendSkipped(accum, options, lastWasWhite);
            return;
        }
        accum.append(' ');
        lastWasWhite = true;
        return;
    } else {
        lastWasWhite = false;
        reachedNonWhite = true;
        if (skipped) {
            appendSkipped(accum, options, lastWasWhite);
            return;
        }
    }
    appendEscaped(codePoint, accum, options, EscapeMode.base, CoreCharset.utf, null);
}

private static void appendSkipped(QuietAppendable accum, int options, boolean lastWasWhite) {
    if (lastWasWhite) accum.append(' ');
    else if ((options & TrimLeading) != 0) accum.append(' ');
    else if ((options & TrimTrailing) != 0) return;
}