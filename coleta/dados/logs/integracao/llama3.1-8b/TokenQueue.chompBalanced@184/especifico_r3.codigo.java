private boolean isEscaped() {
    if (!isEmpty()) {
        char c = current();
        return c == Esc;
    }
    return false;
}

private boolean isSingleQuote() {
    return matches('\'');
}

private boolean isDoubleQuote() {
    return matches('"');
}

private boolean isOpenDelimiter(char c) {
    return c == current() && !isEscaped() && !isSingleQuote() && !isDoubleQuote();
}

private boolean isCloseDelimiter(char c) {
    return c == current() && !isEscaped() && !isSingleQuote() && !isDoubleQuote();
}

private String chompBalancedHelper(char open, char close, int depth) {
    StringBuilder accum = StringUtil.borrowBuilder();
    char prev = 0;

    do {
        if (isEmpty()) break;
        char c = consume();
        if (prev == Esc) {
            if (c == 'Q') {
                accum.append(c);
                inRegexQE = true;
            } else if (c == 'E') {
                accum.append(c);
                inRegexQE = false;
            } else {
                accum.append(c);
            }
        } else {
            if (inSingle || inDouble || inRegexQE) {
                accum.append(c);
            } else if (isOpenDelimiter(c)) {
                depth++;
                if (depth > 1) accum.append(c); // don't include the outer match pair in the return
            } else if (isCloseDelimiter(c)) {
                depth--;
                if (depth > 0) accum.append(c);
            } else {
                accum.append(c);
            }
        }
        prev = c;
    } while (depth > 0);

    String out = StringUtil.releaseBuilder(accum);
    if (depth > 0) {
        reader.rewindToMark(); // restore position if we don't have a balanced string
        Validate.fail("Did not find balanced marker at '" + out + "'");
    }
    return out;
}

private String chompBalanced(char open, char close) {
    return chompBalanced(open, close, 0);
}

private String chompBalancedRemainder(char open, char close) {
    return chompBalanced(open, close, 1);
}

private boolean inSingle = false;
private boolean inDouble = false;
private boolean inRegexQE = false;

private boolean isOpenDelimiter(char c) {
    return c == current() && !isEscaped() && !isSingleQuote() && !isDoubleQuote();
}

private boolean isCloseDelimiter(char c) {
    return c == current() && !isEscaped() && !isSingleQuote() && !isDoubleQuote();
}

private String chompBalancedHelper(char open, char close, int depth) {
    // ...
}

private String chompBalanced(char open, char close) {
    return chompBalancedHelper(open, close, 0);
}

private String chompBalancedRemainder(char open, char close) {
    return chompBalancedHelper(open, close, 1);
}