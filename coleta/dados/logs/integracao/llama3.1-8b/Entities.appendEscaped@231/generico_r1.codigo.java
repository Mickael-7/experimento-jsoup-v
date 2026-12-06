private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
    CoreCharset coreCharset, CharsetEncoder fallback) {
    if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT) {
        escapeChar(codePoint, accum, escapeMode, options);
    } else {
        escapeCodePoint(codePoint, accum, fallback, coreCharset, escapeMode);
    }
}

private static void escapeChar(int codePoint, QuietAppendable accum, EscapeMode escapeMode, int options) {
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
            else accum.append(codePoint);
            break;
        case '\'':
            appendApos(accum, options, escapeMode);
            break;
        case 0x9:
        case 0xA:
        case 0xD:
            accum.append(codePoint);
            break;
        default:
            if (codePoint < 0x20 || !canEncode(coreCharset, codePoint, fallback)) {
                appendEncoded(accum, escapeMode, codePoint);
            } else {
                accum.append(codePoint);
            }
    }
}

private static void escapeCodePoint(int codePoint, QuietAppendable accum, CharsetEncoder fallback, CoreCharset coreCharset, EscapeMode escapeMode) {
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