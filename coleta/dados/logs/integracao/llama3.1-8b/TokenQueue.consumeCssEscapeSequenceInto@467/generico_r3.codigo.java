private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        appendEscaped(out, Unicode_Null);
        return;
    }

    char c = consume();
    if (c == Esc) {
        char firstEscaped = consume();
        if (!StringUtil.isHexDigit(firstEscaped)) {
            appendEscaped(out, firstEscaped);
        } else {
            reader.unconsume(); // put back the first hex digit
            String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6); // consume up to 6 hex digits
            int codePoint;
            try {
                codePoint = Integer.parseInt(hexString, 16);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid escape sequence: " + hexString, e);
            }
            if (isValidCodePoint(codePoint)) {
                appendEscapedCodepoint(out, codePoint);
            } else {
                appendEscaped(out, Unicode_Null);
            }

            if (!isEmpty()) {
                char next = current();
                if (next == '\r') {
                    // Since there's currently no input preprocessing, check for CRLF here.
                    // https://www.w3.org/TR/css-syntax-3/#input-preprocessing
                    advance();
                    if (!isEmpty() && next == '\n') advance();
                } else if (next == ' ' || next == '\t' || isNewline(next)) {
                    advance();
                }
            }
        }
    } else {
        appendEscaped(out, c);
    }
}

private static void appendEscapedCodepoint(StringBuilder out, int codePoint) {
    out.append(Esc).append(Integer.toHexString(codePoint)).append(' ');
}