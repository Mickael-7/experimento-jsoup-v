    private void consumeCssEscapeSequenceInto(StringBuilder out) {
        char escapedChar = consume();
        if (escapedChar == Unicode_Null) {
            out.append(Replacement);
            return;
        }

        if (!StringUtil.isHexDigit(escapedChar)) {
            out.append(escapedChar);
            return;
        }

        // Put back the first hex digit
        reader.unconsume();
        String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6);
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
                advance();
                if (!isEmpty() && current() == '\n') {
                    advance();
                }
            } else if (c == ' ' || c == '\t' || isNewline(c)) {
                advance();
            }
        }
    }