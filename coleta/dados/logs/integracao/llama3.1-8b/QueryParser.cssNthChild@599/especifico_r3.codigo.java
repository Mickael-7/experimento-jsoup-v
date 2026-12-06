private Evaluator cssNthChild(boolean last, boolean ofType) {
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
        ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
        : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
}

private Evaluator parseNthChild(boolean last, boolean ofType) {
    String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens()));
    int step = parseNthStep(arg);
    int offset = parseNthOffset(arg);
    return ofType
        ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
        : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
}

private int parseNthStep(String arg) {
    Matcher stepOffsetM, stepM;
    if ((stepOffsetM = NthStepOffset.matcher(arg)).matches()) {
        if (stepOffsetM.group(3) != null) // has digits, like 3n+2 or -3n+2
            return Integer.parseInt(stepOffsetM.group(1).replaceFirst("^\\+", ""));
        else // no digits, might be like n+2, or -n+2. if group(2) == "-", it’s -1;
            return "-".equals(stepOffsetM.group(2)) ? -1 : 1;
    } else if ((stepM = NthOffset.matcher(arg)).matches()) {
        return Integer.parseInt(stepM.group().replaceFirst("^\\+", ""));
    } else {
        throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
    }
}

private int parseNthOffset(String arg) {
    Matcher stepOffsetM;
    if ((stepOffsetM = NthStepOffset.matcher(arg)).matches()) {
        return stepOffsetM.group(4) != null ? Integer.parseInt(stepOffsetM.group(4).replaceFirst("^\\+", "")) : 0;
    } else {
        throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
    }
}

private Evaluator cssNthChild(boolean last, boolean ofType) {
    return parseNthChild(last, ofType);
}