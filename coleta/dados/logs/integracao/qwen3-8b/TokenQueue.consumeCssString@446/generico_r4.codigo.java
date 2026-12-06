public String consumeCssString() {
    char quote = consume();
    Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");
    StringBuilder out = new StringBuilder();
    while (!isEmpty()) {
        char c = consume();
        if (c == quote) {
            return out.toString();
        }
        if (c == '\\') {
            if (isEmpty()) {
                out.append(Replacement);
                continue;
            }
            char next = current();
            if (isNewline(next)) {
                char newline = consume();
                if (newline == '\r' && current() == '\n') {
                    advance();
                }
            } else {
                consumeCssEscapeSequenceInto(out);
            }
        } else {
            Validate.isFalse(isNewline(c), "Unescaped newline in CSS string");
            out.append(c == Unicode_Null ? Replacement : c);
        }
    }
    throw new IllegalArgumentException("Unclosed CSS string");
}