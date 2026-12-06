private String chompBalanced(char open, char close) {
    return chompBalanced(open, close, 0);
}

private String chompBalanced(char open, char close, int depth) {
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
            if      (c == 'Q') inRegexQE = true;
            else if (c == 'E') inRegexQE = false;
            accum.append(c);
        } else {
            if      (c == '\'' && c != open && !inDouble) inSingle = !inSingle;
            else if (c == '"'  && c != open && !inSingle) inDouble = !inDouble;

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

private boolean chompBalancedRemainder(int depth) {
    if (depth == 0) return false;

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
            if      (c == 'Q') inRegexQE = true;
            else if (c == 'E') inRegexQE = false;
            accum.append(c);
        } else {
            if      (c == '\'' && c != open && !inDouble) inSingle = !inSingle;
            else if (c == '"'  && c != open && !inSingle) inDouble = !inDouble;

            if (inSingle || inDouble || inRegexQE) {
                accum.append(c);
            } else if (c == open) {
                depth++;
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
    return true;
}

/**
 * Pulls a balanced string off the queue. E.g. if queue is "(one (two) three) four", (,) will return "one (two) three",
 * and leave " four" on the queue. Unbalanced openers and closers can be quoted (with ' or ") or escaped (with \).
 * Those escapes will be left in the returned string, which is suitable for regexes (where we need to preserve the
 * escape), but unsuitable for contains text strings; use unescape for that.

 @param open opener
 @param close closer
 @return data matched from the queue
 */
public String chompBalanced(char open, char close) {
    return chompBalanced(open, close, 0);
}

/**
 * Consume the remainder of a group whose opening delimiter has already been consumed. The closing delimiter is
 * consumed but excluded from the result. Quotes and escapes follow {@link #chompBalanced(char, char)}.
 * If the group is unbalanced, restore the queue position.

 @param open opener
 @return remaining group contents, excluding the closing delimiter
 @throws IllegalArgumentException if the group is unbalanced
 @since 1.24.1
 */
public String chompBalancedRemainder(char open, char close) {
    return chompBalancedRemainder(open, close, 0);
}

private String chompBalancedRemainder(char open, char close, int depth) {
    return chompBalanced(open, close, depth);
}

public String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        q.advance();
        if (q.isEmpty()) {
            // If the character is the first character and is a "-" (U+002D), and there is no second character, then
            // the escaped character.
            appendEscaped(out, Hyphen_Minus);
        } else {
            out.append(Hyphen_Minus);

            char secondChar = q.current();
            if (StringUtil.isDigit(secondChar)) {
                // If the character is the second character and is in the range [0-9] (U+0030 to U+0039) and the
                // first character is a "-" (U+002D), then the character escaped as code point.
                appendEscapedCodepoint(out, q.consume());
            }
        }
    } else if (StringUtil.isDigit(firstChar)) {
        // If the character is the first character and is in the range [0-9] (U+0030 to U+0039), then the character
        // escaped as code point.
        appendEscapedCodepoint(out, q.consume());
    }

    while (!q.isEmpty()) {
        // Note: It's fine to iterate on chars because non-ASCII characters are never escaped. So surrogate pairs
        // are kept intact.
        char c = q.consume();
        if (c == Unicode_Null) {
            // If the character is NULL (U+0000), then the REPLACEMENT CHARACTER (U+FFFD).
            out.append(Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            // If the character is in the range [\1-\1f] (U+0001 to U+001F) or is U+007F, then the character
            // escaped as code point.
            appendEscapedCodepoint(out, c);
        } else if (isIdent(c)) {
            // If the character is not handled by one of the above rules and is greater than or equal to U+0080,
            // is "-" (U+002D) or "_" (U+005F), or is in one of the ranges [0-9] (U+0030 to U+0039),
            // [A-Z] (U+0041 to U+005A), or [a-z] (U+0061 to U+007A), then the character itself.
            out.append(c);
        } else {
            // Otherwise, the escaped character.
            appendEscaped(out, c);
        }
    }

    q.close();
    return StringUtil.releaseBuilder(out);
}

private boolean isIdent(char c) {
    return isIdentStart(c) && (c == Hyphen_Minus || StringUtil.isDigit(c));
}

private boolean isIdentStart(char c) {
    return c == '_' || StringUtil.isAsciiLetter(c) || isNonAscii(c);
}

private boolean isNonAscii(char c) {
    return c >= '\u0080';
}

private String consumeCssIdentifier() {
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
            if (!isEmpty() && isNewline(current())) {
                // Not a valid escape sequence. This is treated as the end of the CSS identifier.
                reader.rewindToMark();
                break;
            } else {
                reader.unmark();
                consumeCssEscapeSequenceInto(out);
            }
        } else {