private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
    CoreCharset coreCharset, CharsetEncoder fallback) {
    if (shouldDrop(codePoint, escapeMode)) return;
    if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT) {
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
                accum.append((char) codePoint);
                break;
            default:
                if (!canEncode(coreCharset, codePoint, fallback)) appendEncoded(accum, escapeMode, codePoint);
                else accum.append((char) codePoint);
        }
    } else {
        if (!canEncode(coreCharset, codePoint, fallback)) appendEncoded(accum, escapeMode, codePoint);
        else accum.append(codePoint);
    }
}

private static boolean shouldDrop(int codePoint, EscapeMode escapeMode) {
    return escapeMode == EscapeMode.xhtml && !isValidXmlChar(codePoint);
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

private static void appendEncoded(QuietAppendable accum, EscapeMode escapeMode, int codePoint) {
    final String name = escapeMode.nameForCodepoint(codePoint);
    if (!emptyName.equals(name)) // ok for identity check
        accum.append('&').append(name).append(';');
    else
        accum.append("&#x").append(Integer.toHexString(codePoint)).append(';');
}

private static boolean canEncode(final CoreCharset charset, final int codePoint, final CharsetEncoder fallback) {
    // todo add more charset tests if impacted by Android's bad perf in canEncode
    switch (charset) {
        case ascii:
            return codePoint < 0x80;
        case utf:
            // reject unpaired UTF-16 surrogate code units; valid supplementary code points are outside this range
            return codePoint < Character.MIN_SURROGATE || codePoint > Character.MAX_SURROGATE;
        default:
            if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT)
                return fallback.canEncode((char) codePoint);

            // check the complete UTF-16 pair; checking only the low 16 bits could accept an unencodable code point
            char[] chars = charBuf.get();
            int len = Character.toChars(codePoint, chars, 0);
            return fallback.canEncode(CharBuffer.wrap(chars, 0, len));
    }
}

private static boolean isValidXmlChar(int codePoint) {
    // https://www.w3.org/TR/2006/REC-xml-20060816/Overview.html#charsets
    // Char	   ::=   	#x9 | #xA | #xD | [#x20-#xD7FF] | [#xE000-#xFFFD] | [#x10000-#x10FFFF]	any Unicode character, excluding the surrogate blocks, FFFE, and FFFF.
    return (codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD || (codePoint >= 0x20 && codePoint <= 0xD7FF)
        || (codePoint >= 0xE000 && codePoint <= 0xFFFD) || (codePoint >= 0x10000 && codePoint <= 0x10FFFF));
}