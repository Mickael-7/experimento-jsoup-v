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

private Evaluator cssAttribute(String query, int pos, boolean extendedValues) {
    int start = pos + 1;
    while (start < query.length() && query.charAt(start) == ' ') {
        start++;
    }
    if (start >= query.length()) {
        throw new Selector.SelectorParseException("Attribute name expected");
    }
    int end = start;
    while (end < query.length() && query.charAt(end) != ' ' && query.charAt(end) != ']') {
        end++;
    }
    if (end == start) {
        throw new Selector.SelectorParseException("Attribute name expected");
    }
    String attribute = query.substring(start, end);
    start = end + 1;
    while (start < query.length() && query.charAt(start) == ' ') {
        start++;
    }
    if (start >= query.length()) {
        throw new Selector.SelectorParseException("Attribute operator expected");
    }
    int endOperator = start;
    while (endOperator < query.length() && query.charAt(endOperator) != ' ' && query.charAt(endOperator) != ']') {
        endOperator++;
    }
    if (endOperator == start) {
        throw new Selector.SelectorParseException("Attribute operator expected");
    }
    String operator = query.substring(start, endOperator);
    start = endOperator + 1;
    while (start < query.length() && query.charAt(start) == ' ') {
        start++;
    }
    if (start >= query.length()) {
        throw new Selector.SelectorParseException("Attribute value expected");
    }
    int endValue = start;
    while (endValue < query.length() && query.charAt(endValue) != ' ' && query.charAt(endValue) != ']') {
        endValue++;
    }
    if (endValue == start) {
        throw new Selector.SelectorParseException("Attribute value expected");
    }
    String value = query.substring(start, endValue);
    start = endValue + 1;
    while (start < query.length() && query.charAt(start) == ' ') {
        start++;
    }
    if (start >= query.length()) {
        throw new Selector.SelectorParseException("Closing bracket expected");
    }
    int end = start;
    while (end < query.length() && query.charAt(end) != ']') {
        end++;
    }
    if (end == start) {
        throw new Selector.SelectorParseException("Closing bracket expected");
    }
    String closingBracket = query.substring(start, end + 1);
    if (!closingBracket.equals("]")) {
        throw new Selector.SelectorParseException("Closing bracket expected");
    }
    return cssAttributeOperator(attribute, operator, value, extendedValues);
}

private Evaluator cssAttributeOperator(String attribute, String operator, String value, boolean extendedValues) {
    Validate.notEmpty(attribute, "Attribute name expected");
    Validate.notEmpty(operator, "Attribute operator expected");
    Validate.notEmpty(value, "Attribute value expected");
    AttributeOperator attrOperator = null;
    for (AttributeOperator candidate : AttributeOperators) {
        if (candidate.symbol.equals(operator)) {
            attrOperator = candidate;
            break;
        }
    }
    Validate.notNull(attrOperator, "Unknown attribute operator: " + operator);
    CaseSensitivity flag = CaseSensitivity.Default;
    if (value.endsWith("i")) {
        flag = CaseSensitivity.Insensitive;
    } else if (value.endsWith("s")) {
        flag = CaseSensitivity.Sensitive;
    }
    value = value.substring(0, value.length() - 1);
    switch (attrOperator) {
        case Equals:
            return new Evaluator.AttributeWithValue(attribute, value, flag);
        case NotEquals:
            return new Evaluator.AttributeWithValueNot(attribute, value, flag);
        case StartsWith:
            return new Evaluator.AttributeWithValueStarting(attribute, value, flag);
        case EndsWith:
            return new Evaluator.AttributeWithValueEnding(attribute, value, flag);
        case Contains:
            return new Evaluator.AttributeWithValueContaining(attribute, value, flag);
        case ContainsToken:
            return new Evaluator.AttributeWithValueContainingToken(attribute, value, flag);
        case DashMatch:
            return new Evaluator.AttributeWithValueDashPrefix(attribute, value, flag);
        default:
            throw new IllegalArgumentException("Unknown attribute operator: " + attrOperator);
    }
}