private Evaluator cssNthChild(boolean last, boolean ofType) {
    return nthChild(last, ofType, parsePseudoArgument(":nth-child", asciiLowerCase(trimAsciiWhitespace(consumeParens()))));
}

private Evaluator nthChild(boolean last, boolean ofType, String pseudoArgument) {
    return ofType
        ? (last ? new Evaluator.IsNthLastOfType(parseStep(pseudoArgument), parseOffset(pseudoArgument)) : new Evaluator.IsNthOfType(parseStep(pseudoArgument), parseOffset(pseudoArgument)))
        : (last ? new Evaluator.IsNthLastChild(parseStep(pseudoArgument), parseOffset(pseudoArgument)) : new Evaluator.IsNthChild(parseStep(pseudoArgument), parseOffset(pseudoArgument)));
}

private int parseStep(String pseudoArgument) {
    if ("odd".equals(pseudoArgument) || "even".equals(pseudoArgument)) {
        return pseudoArgument.equals("odd") ? 2 : 0;
    } else {
        Matcher stepM = NthOffset.matcher(pseudoArgument);
        if (stepM.matches()) {
            return Integer.parseInt(stepM.group().replaceFirst("^\\+", ""));
        } else {
            throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", pseudoArgument);
        }
    }
}

private int parseOffset(String pseudoArgument) {
    Matcher stepOffsetM = NthStepOffset.matcher(pseudoArgument);
    if (stepOffsetM.matches()) {
        return stepOffsetM.group(4) != null ? Integer.parseInt(stepOffsetM.group(4).replaceFirst("^\\+", "")) : 0;
    } else {
        throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", pseudoArgument);
    }
}