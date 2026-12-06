private Evaluator peekCssAttribute(String query, int pos, boolean extendedValues) {
    StringBuilder attributeBuilder = new StringBuilder();
    boolean inQuote = false;
    boolean inSquareBracket = false;
    for (int i = pos + 1; i < query.length(); i++) {
        char c = query.charAt(i);
        if (c == '\\') {
            i++;
            continue;
        }
        if (inQuote) {
            if (c == inQuote) inQuote = false;
        } else if (c == '\'' || c == '"') {
            inQuote = c;
        } else if (extendedValues && c == '[') {
            inSquareBracket = true;
        } else if (inSquareBracket && c == ']') {
            inSquareBracket = false;
        } else if (inSquareBracket || inQuote) {
            attributeBuilder.append(c);
        } else if (c == ']' && inSquareBracket) {
            break;
        }
    }
    if (inQuote) {
        throw new Selector.SelectorParseException("Did not find closing quote at '%s'", query.substring(pos));
    }
    if (inSquareBracket) {
        throw new Selector.SelectorParseException("Did not find closing square bracket at '%s'", query.substring(pos));
    }
    return attributeBuilder.length() == 0 ? null : new Evaluator.Attribute(attributeBuilder.toString());
}