private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
    CoreCharset coreCharset, CharsetEncoder fallback) {
    if (isValidXmlChar(codePoint) && EscapeMode.xhtml == escapeMode) {
        return;
    }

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
                if (!canEncode(coreCharset, codePoint, fallback)) {
                    appendEncoded(accum, escapeMode, codePoint);
                } else {
                    accum.append((char) codePoint);
                }
        }
    } else {
        if (!canEncode(coreCharset, codePoint, fallback)) {
            appendEncoded(accum, escapeMode, codePoint);
        } else {
            char[] chars = charBuf.get();
            int len = Character.toChars(codePoint, chars, 0);
            accum.append(chars, 0, len);
        }
    }
}

private static boolean isValidXmlChar(int codePoint) {
    // https://www.w3.org/TR/2006/REC-xml-20060816/Overview.html#charsets
    // Char	   ::=   	#x9 | #xA | #xD | [#x20-#xD7FF] | [#xE000-#xFFFD] | [#x10000-#x10FFFF]	any Unicode character, excluding the surrogate blocks, FFFE, and FFFF.
    return (codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD || (codePoint >= 0x20 && codePoint <= 0xD7FF)
        || (codePoint >= 0xE000 && codePoint <= 0xFFFD) || (codePoint >= 0x10000 && codePoint <= 0x10FFFF));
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