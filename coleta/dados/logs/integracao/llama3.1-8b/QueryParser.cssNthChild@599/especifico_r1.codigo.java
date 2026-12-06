private Evaluator cssNthChild(boolean last, boolean ofType) {
    return cssNthChild(false, last, ofType);
}

private Evaluator cssNthChild(boolean isLast, boolean ofType, boolean web) {
    return cssNthChild(isLast, ofType, web, false);
}

private Evaluator cssNthChild(boolean isLast, boolean ofType, boolean web, boolean hasArg) {
    if (!hasArg) {
        return cssNthChildWithoutArg(isLast, ofType, web);
    } else {
        return cssNthChildWithArg(isLast, ofType, web);
    }
}

private Evaluator cssNthChildWithoutArg(boolean isLast, boolean ofType, boolean web) {
    return ofType ? (isLast ? new Evaluator.IsNthLastOfType() : new Evaluator.IsNthOfType()) : (isLast ? new Evaluator.IsNthLastChild() : new Evaluator.IsNthChild());
}

private Evaluator cssNthChildWithArg(boolean isLast, boolean ofType, boolean web) {
    String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens())); // arg is like "odd", or "-n+2", within nth-child(odd)
    final int step, offset;
    if ("odd".equals(arg)) {
        step = 2;
        offset = 1;
    } else if ("even".equals(arg)) {
        step = 2;
        offset = 0;
    } else {
        Matcher stepOffsetM, stepM;
        if ((stepOffsetM = NthStepOffset.matcher(arg)).matches()) {
            if (stepOffsetM.group(3) != null) // has digits, like 3n+2 or -3n+2
                step = Integer.parseInt(stepOffsetM.group(1).replaceFirst("^\\+", ""));
            else // no digits, might be like n+2, or -n+2. if group(2) == "-", it’s -1;
                step = "-".equals(stepOffsetM.group(2)) ? -1 : 1;
            offset =
                stepOffsetM.group(4) != null ? Integer.parseInt(stepOffsetM.group(4).replaceFirst("^\\+", "")) : 0;
        } else if ((stepM = NthOffset.matcher(arg)).matches()) {
            step = 0;
            offset = Integer.parseInt(stepM.group().replaceFirst("^\\+", ""));
        } else {
            throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
        }
    }

    return ofType
        ? (isLast ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
        : (isLast ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
}

private static final Pattern NthStepOffset = Pattern.compile("(([+-])?(\\d+)?)n(\\s*([+-])?\\s*\\d+)?", Pattern.CASE_INSENSITIVE);
private static final Pattern NthOffset = Pattern.compile("([+-])?(\\d+)");