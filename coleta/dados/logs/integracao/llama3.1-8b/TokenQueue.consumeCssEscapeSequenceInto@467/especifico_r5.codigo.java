private void consumeCssEscapeSequenceInto(StringBuilder out) {
    char c = current();
    if (isEmpty() || c != '\\') {
        out.append(Replacement);
        return;
    }

    advance(); // consume the backslash
    c = current();
    if (Character.isLetterOrDigit(c)) {
        out.append(c);
    } else {
        reader.unmark();
        consumeCssEscapeSequenceIntoEscaped(out);
    }
}

private void consumeCssEscapeSequenceIntoEscaped(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    char firstEscaped = consume();
    if (!Character.isLetterOrDigit(firstEscaped)) {
        out.append(firstEscaped);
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
            out.appendCodePoint(codePoint);
        } else {
            out.append(Replacement);
        }

        if (!isEmpty()) {
            char c = current();
            if (c == '\r') {
                // Since there's currently no input preprocessing, check for CRLF here.
                // https://www.w3.org/TR/css-syntax-3/#input-preprocessing
                advance();
                if (!isEmpty() && current() == '\n') advance();
            } else if (c == ' ' || c == '\t' || isNewline(c)) {
                advance();
            }
        }
    }
}

private String consumeCssEscapeSequenceInto(StringBuilder out) {
    char c = current();
    if (isEmpty() || c != '\\') {
        out.append(Replacement);
        return StringUtil.releaseBuilder(out);
    }

    advance(); // consume the backslash
    return consumeCssEscapeSequenceIntoEscaped(out);
}

private String consumeCssEscapeSequenceIntoEscaped(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return StringUtil.releaseBuilder(out);
    }

    String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6); // consume up to 6 hex digits
    int codePoint;
    try {
        codePoint = Integer.parseInt(hexString, 16);
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Invalid escape sequence: " + hexString, e);
    }
    if (isValidCodePoint(codePoint)) {
        out.appendCodePoint(codePoint);
    } else {
        out.append(Replacement);
    }

    if (!isEmpty()) {
        char c = current();
        if (c == '\r') {
            // Since there's currently no input preprocessing, check for CRLF here.
            // https://www.w3.org/TR/css-syntax-3/#input-preprocessing
            advance();
            if (!isEmpty() && current() == '\n') advance();
        } else if (c == ' ' || c == '\t' || isNewline(c)) {
            advance();
        }
    }
    return StringUtil.releaseBuilder(out);
}