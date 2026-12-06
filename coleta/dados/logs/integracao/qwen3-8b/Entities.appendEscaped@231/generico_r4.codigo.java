private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
        CoreCharset coreCharset, CharsetEncoder fallback) {
    if (escapeMode == EscapeMode.xhtml && !isValidXmlChar(codePoint)) {
        return;
    }

    final char c = (char) codePoint;
    if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT) {
        handleAsciiCharacter(c, accum, options, escapeMode, coreCharset, fallback);
    } else {
        handleSupplementaryCharacter(codePoint, accum, coreCharset, fallback);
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

private static void handleSupplementaryCharacter(int codePoint, QuietAppendable accum, CoreCharset coreCharset,
        CharsetEncoder fallback) {
    if (canEncode(coreCharset, codePoint, fallback)) {
        char[] chars = charBuf.get();
        int len = Character.toChars(codePoint, chars, 0);
        accum.append(chars, 0, len);
    } else {
        appendEncoded(accum, escapeMode, codePoint);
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