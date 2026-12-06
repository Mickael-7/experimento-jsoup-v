private Evaluator cssNthSelector(boolean last, boolean ofType) {
    if (last) {
        if (ofType) {
            return lastOfTypeSelector();
        } else {
            return lastChildSelector();
        }
    } else {
        if (ofType) {
            return nthOfTypeSelector();
        } else {
            return nthChildSelector();
        }
    }
}

private Evaluator lastOfTypeSelector() {
    return new Evaluator.IsNthLastOfType(0, 1);
}

private Evaluator lastChildSelector() {
    return new Evaluator.IsNthLastChild(0, 1);
}

private Evaluator nthOfTypeSelector() {
    return new Evaluator.IsNthOfType(0, 1);
}

private Evaluator nthChildSelector() {
    return new Evaluator.IsNthChild(0, 1);
}

// pseudo selector :nth-child, :nth-last-child, :nth-of-type, :nth-last-of-type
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

    return cssNthSelector(last, ofType).with(step, offset);
}

// Helper methods
private Evaluator IsNthChild(int step, int offset) {
    return ofType
        ? new Evaluator.IsNthLastOfType(step, offset)
        : new Evaluator.IsNthChild(step, offset);
}

private Evaluator IsNthLastChild(int step, int offset) {
    return ofType
        ? new Evaluator.IsNthLastOfType(step, offset)
        : new Evaluator.IsNthLastChild(step, offset);
}

private Evaluator IsNthOfType(int step, int offset) {
    return ofType
        ? new Evaluator.IsNthOfType(step, offset)
        : new Evaluator.IsNthChild(step, offset);
}

private Evaluator IsNthLastOfType(int step, int offset) {
    return ofType
        ? new Evaluator.IsNthLastOfType(step, offset)
        : new Evaluator.IsNthLastChild(step, offset);
}