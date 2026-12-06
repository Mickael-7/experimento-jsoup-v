private String consumeCssString() {
    char quote = consume();
    Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");

    StringBuilder out = new StringBuilder();
    consumeCssStringBody(out, quote);
    return out.toString();
}

private void consumeCssStringBody(StringBuilder out, char quote) {
    while (!isEmpty()) {
        char c = consume();
        if (c == quote) return;

        if (c == '\\') {
            if (isEmpty()) break;
            if (isNewline(current())) {
                char newline = consume();
                if (newline == '\r' && current() == '\n') advance();
            } else consumeCssEscapeSequenceInto(out);
        } else {
            Validate.isFalse(isNewline(c), "Unescaped newline in CSS string");
            out.append(c == Unicode_Null ? Replacement : c);
        }
    }
    throw new IllegalArgumentException("Unclosed CSS string");
}