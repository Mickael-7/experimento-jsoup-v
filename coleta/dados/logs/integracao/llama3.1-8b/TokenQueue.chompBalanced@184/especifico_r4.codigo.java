private String chompBalanced(char open, char close) {
    return chompBalanced(open, close, 0);
}

private String chompBalanced(char open, char close, int depth) {
    chompBalanced(open, close, depth, 0);
}

private String chompBalancedRemainder(char open, char close) {
    return chompBalanced(open, close, 1);
}

private String chompBalanced(char open, char close, int depth, int initialDepth) {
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
                if (depth > initialDepth) accum.append(c); // don't include the outer match pair in the return
            } else if (c == close) {
                depth--;
                if (depth > 0) accum.append(c);
            } else {
                accum.append(c);
            }
        }
        prev = c;
    } while (depth > 0 && depth != initialDepth);

    String out = StringUtil.releaseBuilder(accum);
    if (depth > 0) {// ran out of queue before seeing enough )
        reader.rewindToMark(); // restore position if we don't have a balanced string
        Validate.fail("Did not find balanced marker at '" + out + "'");
    }
    return out;
}

private boolean isInside(char c) {
    return c == '\'' || c == '"';
}

private boolean isOutside(char c) {
    return c == Esc || c == open || c == close;
}

private String chompBalanced(char open, char close) {
    return chompBalanced(open, close, 0);
}

private String chompBalancedRemainder(char open, char close) {
    return chompBalanced(open, close, 1);
}

private String chompBalanced(char open, char close, int depth) {
    return chompBalanced(open, close, depth, 0);
}

private String chompBalanced(char open, char close, int depth, int initialDepth) {
    if (isEmpty()) return "";

    char c = consume();
    if (c == Esc) {
        if (isEmpty()) return "";
        c = consume();
        if (c == 'Q') return chompBalanced(open, close, depth, initialDepth);
        else if (c == 'E') return chompBalanced(open, close, depth, initialDepth);
        else return chompBalanced(open, close, depth, initialDepth);
    } else if (isInside(c)) {
        return chompBalanced(open, close, depth, initialDepth);
    } else if (isOutside(c)) {
        return chompBalanced(open, close, depth - 1, initialDepth);
    } else {
        return chompBalanced(open, close, depth, initialDepth);
    }
}

private String chompBalanced(char open, char close) {
    return chompBalanced(open, close, 0);
}

private String chompBalancedRemainder(char open, char close) {
    return chompBalanced(open, close, 1);
}

private String chompBalanced(char open, char close, int depth) {
    chompBalanced(open, close, depth, 0);
}

private String chompBalanced(char open, char close, int depth, int initialDepth) {
    reader.mark();
    while (!isEmpty()) {
        char c = current();
        if (c == Esc) {
            advance();
            c = current();
            if (c == 'Q') {
                return chompBalanced(open, close, depth, initialDepth);
            } else if (c == 'E') {
                return chompBalanced(open, close, depth, initialDepth);
            } else {
                advance();
                c = current();
            }
        } else if (c == open) {
            depth++;
            advance();
            if (depth > initialDepth) {
                if (matches(open)) {
                    depth++;
                    advance();
                }
            }
        } else if (c == close) {
            depth--;
            if (depth > 0) {
                if (matches(close)) {
                    depth--;
                    advance();
                }
            }
        } else {
            advance();
        }
    }
    reader.rewindToMark();
    Validate.fail("Did not find balanced marker");
    return "";
}