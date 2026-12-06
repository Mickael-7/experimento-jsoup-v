    public String consumeCssIdentifier() {
        if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");

        String identifier = reader.consumeMatching(TokenQueue::isIdent);
        char c = current();
        if (c != Esc && c != Unicode_Null) {
            return identifier;
        }

        StringBuilder out = StringUtil.borrowBuilder();
        if (!identifier.isEmpty()) {
            out.append(identifier);
        }

        consumeEscapedCssIdentifier(out);
        return StringUtil.releaseBuilder(out);
    }

    private void consumeEscapedCssIdentifier(StringBuilder out) {
        while (!isEmpty()) {
            char c = current();
            if (isIdent(c)) {
                out.append(consume());
            } else if (c == Unicode_Null) {
                advance();
                out.append(Replacement);
            } else if (c == Esc) {
                reader.mark();
                advance();
                if (!isEmpty() && isNewline(current())) {
                    reader.rewindToMark();
                    break;
                } else {
                    reader.unmark();
                    consumeCssEscapeSequenceInto(out);
                }
            } else {
                break;
            }
        }
    }

    private void consumeCssEscapeSequenceInto(StringBuilder out) {
        if (isEmpty()) {
            out.append(Replacement);
            return;
        }

        char firstEscaped = consume();
        if (!StringUtil.isHexDigit(firstEscaped)) {
            out.append(firstEscaped);
        } else {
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
                    if (!isEmpty() && current() == '\n') advance();
                } else if (c == ' ' || c == '\t' || isNewline(c)) {
                    advance();
                }
            }
        }
    }