private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
    CoreCharset coreCharset, CharsetEncoder fallback) {
    if (escapeMode == EscapeMode.xhtml && !isValidXmlChar(codePoint)) {
        return;
    }

    if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT) {
        handleAsciiCodePoint(codePoint, accum, options, escapeMode);
    } else {
        appendEncodedOrDirect(accum, codePoint, fallback, coreCharset);
    }
}

private static void handleAsciiCodePoint(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode) {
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
            if (canEncode(coreCharset, codePoint, fallback)) {
                accum.append((char) codePoint);
            } else {
                appendEncoded(accum, escapeMode, codePoint);
            }
    }
}

private static void appendEncodedOrDirect(QuietAppendable accum, int codePoint, CharsetEncoder fallback, CoreCharset coreCharset) {
    if (canEncode(coreCharset, codePoint, fallback)) {
        char[] chars = charBuf.get();
        int len = Character.toChars(codePoint, chars, 0);
        accum.append(chars, 0, len);
    } else {
        appendEncoded(accum, escapeMode, codePoint);
    }
}