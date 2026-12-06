private Evaluator cssNthChild(boolean last, boolean ofType) {
    String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens())); 
    final int step, offset;
    validateArgument(arg);
    if ("odd".equals(arg)) {
        step = 2;
        offset = 1;
    } else if ("even".equals(arg)) {
        step = 2;
        offset = 0;
    } else {
        parseNthStepOffset(arg, step, offset);
    }

    return ofType
        ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
        : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
}

private void validateArgument(String arg) {
    if (!isValidArgument(arg)) {
        throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
    }
}

private boolean isValidArgument(String arg) {
    return parseNthStepOffset(arg, 0, 0);
}

private void parseNthStepOffset(String arg, int step, int offset) {
    Matcher matcher = NthStepOffset.matcher(arg);
    if (matcher.matches()) {
        if (matcher.group(3) != null) {
            step = Integer.parseInt(matcher.group(1).replaceFirst("^\\+", ""));
        } else {
            step = "-".equals(matcher.group(2)) ? -1 : 1;
        }
        offset = matcher.group(4) != null ? Integer.parseInt(matcher.group(4).replaceFirst("^\\+", "")) : 0;
    } else {
        Matcher stepMatcher = NthOffset.matcher(arg);
        if (stepMatcher.matches()) {
            step = 0;
            offset = Integer.parseInt(stepMatcher.group().replaceFirst("^\\+", ""));
        } else {
            throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
        }
    }
}