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

    while (!isEmpty()) {
        c = current();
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
    return StringUtil.releaseBuilder(out);
}