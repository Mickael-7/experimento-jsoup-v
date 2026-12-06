private Evaluator peekCssAttribute(String query, int pos, boolean extendedValues) {
    int start = pos + 1;
    char quote = 0;
    int depth = 1;
    for (int i = start; i < query.length(); i++) {
        char c = query.charAt(i);
        if (c == '\\') {
            i++;
            continue;
        }
        if (quote != 0) {
            if (c == quote) quote = 0;
        } else if (c == '\'' || c == '"') {
            quote = c;
        } else if (extendedValues && c == '[') {
            depth++; // preserve unquoted values such as http://[::1]/
        } else if (c == ']' && --depth == 0) {
            return query.substring(start, i);
        }
    }
    throw new Selector.SelectorParseException("Did not find balanced marker at '%s'", query.substring(start));
}

private static String peekCssAttribute(String query, int pos, boolean extendedValues) {
    int start = pos + 1;
    char quote = 0;
    int depth = 1;
    for (int i = start; i < query.length(); i++) {
        char c = query.charAt(i);
        if (c == '\\') {
            i++;
            continue;
        }
        if (quote != 0) {
            if (c == quote) quote = 0;
        } else if (c == '\'' || c == '"') {
            quote = c;
        } else if (extendedValues && c == '[') {
            depth++; // preserve unquoted values such as http://[::1]/
        } else if (c == ']' && --depth == 0) {
            return query.substring(start, i);
        }
    }
    throw new Selector.SelectorParseException("Did not find balanced marker at '%s'", query.substring(start));
}