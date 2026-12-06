private Evaluator cssNthChild(boolean last, boolean ofType) {
    String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens())); // arg is like "odd", or "-n+2", within nth-child(odd)
    return parseNthChild(arg, last, ofType);
}

private Evaluator parseNthChild(String arg, boolean last, boolean ofType) {
    if ("odd".equals(arg)) {
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(2, 1) : new Evaluator.IsNthOfType(2, 1))
            : (last ? new Evaluator.IsNthLastChild(2, 1) : new Evaluator.IsNthChild(2, 1));
    } else if ("even".equals(arg)) {
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(2, 0) : new Evaluator.IsNthOfType(2, 0))
            : (last ? new Evaluator.IsNthLastChild(2, 0) : new Evaluator.IsNthChild(2, 0));
    }

    return parseNthStepOffset(arg, last, ofType);
}

private Evaluator parseNthStepOffset(String arg, boolean last, boolean ofType) {
    Matcher stepOffsetM = NthStepOffset.matcher(arg);
    if (stepOffsetM.matches()) {
        int step = stepOffsetM.group(3) != null ? Integer.parseInt(stepOffsetM.group(1).replaceFirst("^\\+", "")) : -1;
        int offset = stepOffsetM.group(4) != null ? Integer.parseInt(stepOffsetM.group(4).replaceFirst("^\\+", "")) : 0;
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
            : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
    }

    Matcher stepM = NthOffset.matcher(arg);
    if (stepM.matches()) {
        int offset = Integer.parseInt(stepM.group().replaceFirst("^\\+", ""));
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(0, offset) : new Evaluator.IsNthOfType(0, offset))
            : (last ? new Evaluator.IsNthLastChild(0, offset) : new Evaluator.IsNthChild(0, offset));
    }

    throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
}

private Regex consumeRegex(String pseudo) {
    String regex = consumeParens();
    Validate.notEmpty(regex, pseudo + "(regex) query must not be empty");
    return Regex.compile(regex);
}

private Evaluator matches(boolean own) {
    String query = own ? ":matchesOwn" : ":matches";
    return parseMatches(query, own);
}

private Evaluator parseMatches(String query, boolean own) {
    Regex pattern = consumeRegex(query);
    if (inNodeContext)
        return new NodeEvaluator.MatchesValue(pattern);

    return own
        ? new Evaluator.MatchesOwn(pattern)
        : new Evaluator.Matches(pattern);
}

private Evaluator cssNthChild(boolean last, boolean ofType) {
    String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens())); // arg is like "odd", or "-n+2", within nth-child(odd)
    return parseNthChild(arg, last, ofType);
}

private Evaluator parseNthChild(String arg, boolean last, boolean ofType) {
    if ("odd".equals(arg)) {
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(2, 1) : new Evaluator.IsNthOfType(2, 1))
            : (last ? new Evaluator.IsNthLastChild(2, 1) : new Evaluator.IsNthChild(2, 1));
    } else if ("even".equals(arg)) {
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(2, 0) : new Evaluator.IsNthOfType(2, 0))
            : (last ? new Evaluator.IsNthLastChild(2, 0) : new Evaluator.IsNthChild(2, 0));
    }

    return parseNthChildHelper(arg, last, ofType);
}

private Evaluator parseNthChildHelper(String arg, boolean last, boolean ofType) {
    Matcher stepOffsetM = NthStepOffset.matcher(arg);
    if (stepOffsetM.matches()) {
        int step = stepOffsetM.group(3) != null ? Integer.parseInt(stepOffsetM.group(1).replaceFirst("^\\+", "")) : -1;
        int offset = stepOffsetM.group(4) != null ? Integer.parseInt(stepOffsetM.group(4).replaceFirst("^\\+", "")) : 0;
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
            : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
    }

    Matcher stepM = NthOffset.matcher(arg);
    if (stepM.matches()) {
        int offset = Integer.parseInt(stepM.group().replaceFirst("^\\+", ""));
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(0, offset) : new Evaluator.IsNthOfType(0, offset))
            : (last ? new Evaluator.IsNthLastChild(0, offset) : new Evaluator.IsNthChild(0, offset));
    }

    throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
}

private Evaluator cssNthChild(boolean last, boolean ofType) {
    String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens())); // arg is like "odd", or "-n+2", within nth-child(odd)
    return parseNthChild(arg, last, ofType);
}

private Evaluator parseNthChild(String arg, boolean last, boolean ofType) {
    if ("odd".equals(arg)) {
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(2, 1) : new Evaluator.IsNthOfType(2, 1))
            : (last ? new Evaluator.IsNthLastChild(2, 1) : new Evaluator.IsNthChild(2, 1));
    } else if ("even".equals(arg)) {
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(2, 0) : new Evaluator.IsNthOfType(2, 0))
            : (last ? new Evaluator.IsNthLastChild(2, 0) : new Evaluator.IsNthChild(2, 0));
    }

    return parseNthChildHelper(arg, last, ofType);
}

private Evaluator parseNthChildHelper(String arg, boolean last, boolean ofType) {
    if (arg.contains("n")) {
        Matcher stepOffsetM = NthStepOffset.matcher(arg);
        if (stepOffsetM.matches()) {
            int step = stepOffsetM.group(3) != null ? Integer.parseInt(stepOffsetM.group(1).replaceFirst("^\\+", "")) : -1;
            int offset = stepOffsetM.group(4) != null ? Integer.parseInt(stepOffsetM.group(4).replaceFirst("^\\+", "")) : 0;
            return ofType
                ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
                : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
        }
    }

    Matcher stepM = NthOffset.matcher(arg);
    if (stepM.matches()) {
        int offset = Integer.parseInt(stepM.group().replaceFirst("^\\+", ""));
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(0, offset) : new Evaluator.IsNthOfType(0, offset))
            : (last ? new Evaluator.IsNthLastChild(0, offset) : new Evaluator.IsNthChild(0, offset));
    }

    throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
}

private Evaluator parseMatches(String query, boolean own) {
    Regex pattern = consumeRegex(query);
    if (inNodeContext)
        return new NodeEvaluator.MatchesValue(pattern);

    return own
        ? new Evaluator.MatchesOwn(pattern)
        : new Evaluator.Matches(pattern);
}

private Evaluator parseMatches(String query, boolean own) {
    Regex pattern = consumeRegex(query);
    if (inNodeContext)
        return new NodeEvaluator.MatchesValue(pattern);

    return own
        ? new Evaluator.MatchesOwn(pattern)
        : new Evaluator.Matches(pattern);
}

private Evaluator parseMatches(String query, boolean own) {
    Regex pattern = consumeRegex(query);
    if (inNodeContext)
        return new NodeEvaluator.MatchesValue(pattern);

    return own
        ? new Evaluator.MatchesOwn(pattern)
        : new Evaluator.Matches(pattern);
}

private Evaluator parseMatches(String query, boolean own) {
    Regex pattern = consumeRegex(query);
    if (inNodeContext)
        return new