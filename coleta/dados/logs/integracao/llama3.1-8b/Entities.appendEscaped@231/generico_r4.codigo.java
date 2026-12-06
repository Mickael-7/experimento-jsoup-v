private static void appendEscaped(int codePoint, QuietAppendable accum, int options, EscapeMode escapeMode, CoreCharset coreCharset, CharsetEncoder fallback) {
    // específico para xml 1.0; drop (não codificar) se assim
    if (escapeMode == EscapeMode.xhtml && !isValidXmlChar(codePoint)) {
        return;
    }

    // pares de caracteres suplementares, separação de implementação para eficiência no caso comum de um caractere único (sobe a criar strings, char[]):
    final char c = (char) codePoint;
    if (codePoint < Character.MIN_SUPPLEMENTARY_CODE_POINT) {
        // escapes específicos para HTML:
        switch (c) {
            case '&':
                appendAmp(accum);
                break;
            case 0xA0:
                appendNbsp(accum, escapeMode);
                break;
            case '<':
                appendLt(accum);
                break;
            case '>':
                appendGt(accum);
                break;
            case '"':
                if ((options & ForAttribute) != 0) {
                    appendQuote(accum);
                } else {
                    accum.append(c);
                }
                break;
            case '\'':
                // caso especial para o método Entities.escape(string) quando estamos maximamente escapando. Caso contrário, porque estamos emitindo atributos em "", não há necessidade de escapar.
                appendApos(accum, options, escapeMode);
                break;
            // escapamos controle de ASCII <x20 (exceto tabulação, quebra de linha, retorno de caratela) para conformidade XML (obrigatório) e facilidade de leitura HTML (não obrigatório) - https://www.w3.org/TR/xml/#charsets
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
    } else {
        if (canEncode(coreCharset, codePoint, fallback)) {
            // lê para charBuf - vamos passar por esses passos para evitar objetos de GC o máximo possível (seria uma nova String e um novo char[2] para cada caractere)
            char[] chars = charBuf.get();
            int len = Character.toChars(codePoint, chars, 0);
            accum.append(chars, 0, len);
        } else {
            appendEncoded(accum, escapeMode, codePoint);
        }
    }
}

private static void appendAmp(QuietAppendable accum) {
    accum.append("&amp;");
}

private static void appendNbsp(QuietAppendable accum, EscapeMode escapeMode) {
    if (escapeMode != EscapeMode.xhtml) {
        accum.append("&nbsp;");
    } else {
        accum.append("&#xa0;");
    }
}

private static void appendLt(QuietAppendable accum) {
    accum.append("&lt;");
}

private static void appendGt(QuietAppendable accum) {
    accum.append("&gt;");
}

private static void appendQuote(QuietAppendable accum) {
    accum.append("&quot;");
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