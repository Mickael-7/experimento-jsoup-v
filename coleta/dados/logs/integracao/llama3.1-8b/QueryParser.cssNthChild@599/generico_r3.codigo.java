private Evaluator cssNthChild(boolean last, boolean ofType) {
    String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens())); // arg is like "odd", or "-n+2", within nth-child(odd)
    if ("odd".equals(arg)) {
        return ofType ? new Evaluator.IsNthLastOfType(2, 1) : new Evaluator.IsNthChild(2, 1);
    }
    if ("even".equals(arg)) {
        return ofType ? new Evaluator.IsNthLastOfType(2, 0) : new Evaluator.IsNthChild(2, 0);
    }

    Matcher stepOffsetM, stepM;
    if ((stepOffsetM = NthStepOffset.matcher(arg)).matches()) {
        int step = Integer.parseInt(stepOffsetM.group(1).replaceFirst("^\\+", ""));
        int offset = stepOffsetM.group(4) != null ? Integer.parseInt(stepOffsetM.group(4).replaceFirst("^\\+", "")) : 0;
        return ofType ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthChild(step, offset);
    } else if ((stepM = NthOffset.matcher(arg)).matches()) {
        int offset = Integer.parseInt(stepM.group().replaceFirst("^\\+", ""));
        return ofType ? new Evaluator.IsNthLastOfType(0, offset) : new Evaluator.IsNthChild(0, offset);
    } else {
        throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
    }
}

private static final Pattern NthStepOffset = Pattern.compile("(([+-])?(\\d+)?)n(\\s*([+-])?\\s*\\d+)?", Pattern.CASE_INSENSITIVE);
private static final Pattern NthOffset = Pattern.compile("([+-])?(\\d+)");