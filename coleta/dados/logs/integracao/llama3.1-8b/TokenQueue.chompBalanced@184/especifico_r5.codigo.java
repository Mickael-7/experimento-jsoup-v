private String chompBalanced(char open, char close) {
    return chompBalanced(open, close, 0);
}

private String chompBalanced(char open, char close, int depth) {
    return chompBalancedHelper(reader, open, close, depth);
}

private String chompBalancedHelper(CharacterReader reader, char open, char close, int depth) {
    StringBuilder accum = StringUtil.borrowBuilder();
    char prev = 0;
    boolean inSingle = false;
    boolean inDouble = false;
    boolean inRegexQE = false; // regex \Q .. \E escapes from Pattern.quote()
    reader.mark(); // mark the initial position to restore if needed

    do {
        if (isEmpty()) break;
        char c = consume();
        if (prev == Esc) {
            if (c == 'Q') inRegexQE = true;
            else if (c == 'E') inRegexQE = false;
            accum.append(c);
        } else {
            if (inSingle || inDouble || inRegexQE) {
                accum.append(c);
            } else if (c == open) {
                depth++;
                if (depth > 1) accum.append(c); // don't include the outer match pair in the return
            } else if (c == close) {
                depth--;
                if (depth > 0) accum.append(c);
            } else {
                accum.append(c);
            }
        }
        prev = c;
    } while (depth > 0);

    String out = StringUtil.releaseBuilder(accum);
    if (depth > 0) {// ran out of queue before seeing enough )
        reader.rewindToMark(); // restore position if we don't have a balanced string
        Validate.fail("Did not find balanced marker at '" + out + "'");
    }
    return out;
}

private boolean isValidEscapeSequence(CharacterReader reader) {
    return reader.matches("\\") && reader.matchesAny(new char[] {'Q', 'E'});
}

private boolean isValidEscapeSequence(CharacterReader reader, char next) {
    return reader.matches("\\") && isValidHexDigit(next);
}

private boolean isValidHexDigit(char c) {
    return Character.isLetterOrDigit(c) || c == 'A' || c == 'B' || c == 'C' || c == 'D' || c == 'E' || c == 'F';
}

private boolean isValidEscapeSequence(CharacterReader reader) {
    return reader.matches("\\") && isValidHexDigit(reader.current());
}

private boolean isValidCodePoint(int codePoint) {
    return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}

private void consumeCssEscapeSequenceInto(StringBuilder out, CharacterReader reader) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    char firstEscaped = consume();
    if (!isValidEscapeSequence(reader)) {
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

private boolean matchesWhitespace(CharacterReader reader) {
    return reader.matches(StringUtil::isWhitespace);
}

private boolean isValidIdentifierSequence(CharacterReader reader) {
    return reader.matchesAny(CssIdentifierChars) || reader.matchesAny(new char[] {'-', '_'});
}

private boolean isValidIdentifierSequence(CharacterReader reader, char next) {
    return isValidIdentifierSequence(reader) || (next == '-' && isValidIdentifierSequence(reader));
}

private boolean isValidIdentifierSequence(CharacterReader reader) {
    return reader.matchesAny(new char[] {'-', '_'}) || reader.matchesAny(CssIdentifierChars);
}

private boolean isValidIdentifierSequence(CharacterReader reader, char next) {
    return isValidIdentifierSequence(reader) || (next == '-' && isValidIdentifierSequence(reader));
}

private boolean isValidIdentifierSequence(CharacterReader reader, char first, char second) {
    return isValidIdentifierSequence(reader) || (first == '-' && isValidIdentifierSequence(reader, second));
}

private String consumeCssIdentifier(CharacterReader reader) {
    if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");

    // Fast path for CSS identifiers that don't contain escape sequences.
    String identifier = reader.consumeMatching(TokenQueue::isIdent);
    char c = current();
    if (c != Esc && c != Unicode_Null) {
        // If we didn't end on an Esc or a Null, we consumed the whole identifier
        return identifier;
    }

    // An escape sequence was found. Use a StringBuilder to store the decoded CSS identifier.
    StringBuilder out = StringUtil.borrowBuilder();
    if (!identifier.isEmpty()) {
        // Copy the CSS identifier up to the first escape sequence.
        out.append(identifier);
    }

    while (!isEmpty()) {
        c = current();
        if (isIdent(c)) {
            out.append(consume());
        } else if (c == Unicode_Null) {
            // https://www.w3.org/TR/css-syntax-3/#input-preprocessing
            advance();
            out.append(Replacement);
        } else if (c == Esc) {
            reader.mark(); // keep the backslash available if newline lookahead reaches a buffer boundary
            advance();
            if (!isEmpty() && isValidEscapeSequence(reader)) {
                reader.unmark();
                consumeCssEscapeSequenceInto(out, reader);
            } else {
                reader.rewindToMark();
                break;
            }
        } else {
            break;
        }
    }
    return StringUtil.releaseBuilder(out);
}