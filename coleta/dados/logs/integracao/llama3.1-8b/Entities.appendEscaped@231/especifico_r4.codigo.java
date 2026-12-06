private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode,
    CoreCharset coreCharset, CharsetEncoder fallback) {
    // se estamos em modo XHTML e o caractere não é válido em XML, não o escape
    if (escapeMode == EscapeMode.xhtml && !isValidXmlChar(codePoint)) {
        return;
    }

    // se for um caractere de controle, não o escape
    if (codePoint < 0x20 && codePoint != 0x9 && codePoint != 0xA && codePoint != 0xD) {
        accum.append((char) codePoint);
        return;
    }

    // se for um caractere de espaço em branco, o escape
    if (codePoint == 0xA0) {
        appendNbsp(accum, escapeMode);
        return;
    }

    // se for um caractere de atributo, o escape
    if (codePoint == '"' || codePoint == '\'') {
        appendApos(accum, options, escapeMode);
        return;
    }

    // se for um caractere HTML especial, o escape
    if (codePoint == '&' || codePoint == '<' || codePoint == '>' || codePoint == '\'') {
        appendHtmlSpecial(accum, escapeMode);
        return;
    }

    // se for um caractere ASCII, não o escape
    if (codePoint < 0x80) {
        accum.append((char) codePoint);
        return;
    }

    // se for um caractere UTF-16, o encode
    if (codePoint < Character.MIN_SURROGATE || codePoint > Character.MAX_SURROGATE) {
        accum.append((char) codePoint);
        return;
    }

    // se não for um caractere UTF-16, o encode
    appendEncoded(accum, escapeMode, codePoint);
}

private static void appendHtmlSpecial(QuietAppendable accum, EscapeMode escapeMode) {
    if (escapeMode == EscapeMode.xhtml) {
        accum.append("&");
    } else {
        accum.append("&amp;");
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