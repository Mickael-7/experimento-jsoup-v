private String chompBalanced(char open, char close) {
    if (open == close) {
        return chompBalanced(open, close, 0);
    }

    return chompBalancedRemainder(open, close);
}

private String chompBalancedRemainder(char open, char close) {
    return chompBalancedRemainder(open, close, 0);
}

private String chompBalancedRemainder(char open, char close, int depth) {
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

private boolean isBalanced(char open, char close) {
    return isBalanced(open, close, 0);
}

private boolean isBalanced(char open, char close, int depth) {
    char prev = 0;
    boolean inSingle = false;
    boolean inDouble = false;
    boolean inRegexQE = false; // regex \Q .. \E escapes from Pattern.quote()
    reader.mark(); // mark the initial position to restore if needed

    do {
        if (isEmpty()) return false;
        char c = current();
        if (prev == Esc) {
            if      (c == 'Q') inRegexQE = true;
            else if (c == 'E') inRegexQE = false;
        } else {
            if      (c == '\'' && c != open && !inDouble) inSingle = !inSingle;
            else if (c == '"'  && c != open && !inSingle) inDouble = !inDouble;

            if (inSingle || inDouble || inRegexQE) {
                if (c == close) {
                    depth--;
                    if (depth > 0) return true;
                } else if (c == open) {
                    depth++;
                    if (depth > 1) return true; // don't include the outer match pair in the return
                }
            } else if (c == open) {
                depth++;
                if (depth > 1) return true; // don't include the outer match pair in the return
            } else if (c == close) {
                depth--;
                if (depth > 0) return true;
            } else {
                return true;
            }
        }
        prev = c;
    } while (depth > 0);

    reader.rewindToMark(); // restore position if we don't have a balanced string
    return false;
}

private String chompBalancedHelper(char open, char close, int depth) {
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
    return out;
}

public String chompBalanced(char open, char close, int depth) {
    if (open == close) {
        return chompBalancedHelper(open, close, depth);
    }

    if (isBalanced(open, close)) {
        return chompBalancedHelper(open, close, depth);
    }

    reader.rewindToMark(); // restore position if we don't have a balanced string
    Validate.fail("Did not find balanced marker at '" + chompBalancedHelper(open, close, depth) + "'");
    return "";
}