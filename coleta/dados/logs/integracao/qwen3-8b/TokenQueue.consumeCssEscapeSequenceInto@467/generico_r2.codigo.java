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

        // Revert the escaped character to the stream
        reader.unconsume();

        // Consume up to 6 hex digits
        String hexSequence = reader.consumeMatching(StringUtil::isHexDigit, 6);
        int codePoint;
        try {
            codePoint = Integer.parseInt(hexSequence, 16);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid escape sequence: " + hexSequence, e);
        }

        if (isValidCodePoint(codePoint)) {
            out.appendCodePoint(codePoint);
        } else {
            out.append(Replacement);
        }

        // Handle any following newline or whitespace
        if (!isEmpty()) {
            char nextChar = current();
            if (isNewline(nextChar)) {
                advance();
                if (!isEmpty() && current() == '\n') {
                    advance();
                }
            } else if (nextChar == ' ' || nextChar == '\t') {
                advance();
            }
        }
    }