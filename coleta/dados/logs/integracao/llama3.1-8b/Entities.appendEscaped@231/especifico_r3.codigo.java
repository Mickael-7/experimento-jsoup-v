private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
    CoreCharset coreCharset, CharsetEncoder fallback) {
    if (EscapeMode.xhtml == escapeMode && !isValidXmlChar(codePoint)) {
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
                if (cIsAsciiControl(codePoint)) {
                    accum.append((char) codePoint);
                } else if (!canEncode(coreCharset, codePoint, fallback)) {
                    appendEncoded(accum, escapeMode, codePoint);
                } else {
                    accum.append((char) codePoint);
                }
                break;
        }
    } else {
        if (canEncode(coreCharset, codePoint, fallback)) {
            char[] chars = charBuf.get();
            int len = Character.toChars(codePoint, chars, 0);
            accum.append(chars, 0, len);
        } else {
            appendEncoded(accum, escapeMode, codePoint);
        }
    }
}

private static boolean cIsAsciiControl(int codePoint) {
    return codePoint < 0x20 && codePoint != 0x9 && codePoint != 0xA && codePoint != 0xD;
}

private static void appendEncoded(QuietAppendable accum, EscapeMode escapeMode, int codePoint) {
    final String name = escapeMode.nameForCodepoint(codePoint);
    if (!emptyName.equals(name)) {
        accum.append('&').append(name).append(';');
    } else {
        appendHexEncoded(accum, codePoint);
    }
}

private static void appendHexEncoded(QuietAppendable accum, int codePoint) {
    accum.append("&#x").append(Integer.toHexString(codePoint)).append(';');
}