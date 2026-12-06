private String chompBalanced(char open, char close) {
    Validate.isTrue(open != close, "Open and close characters must be different");
    Validate.isTrue(open != Esc, "Open character must not be the escape character");
    return chompBalanced(open, close, 0);
}

private String chompBalancedRemainder(char open, char close) {
    Validate.isTrue(open != close, "Open and close characters must be different");
    Validate.isTrue(open != Esc, "Open character must not be the escape character");
    return chompBalanced(open, close, 1);
}

private String chompBalanced(char open, char close, int depth) {
    Validate.isTrue(open != close, "Open and close characters must be different");
    Validate.isTrue(open != Esc, "Open character must not be the escape character");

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