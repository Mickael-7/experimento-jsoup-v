    private Evaluator cssNthChild(boolean last, boolean ofType) {
        String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens()));
        return parseNthChildArgument(last, ofType, arg);
    }

    private Evaluator parseNthChildArgument(boolean last, boolean ofType, String arg) {
        if ("odd".equals(arg)) {
            return ofType
                ? new Evaluator.IsNthOfType(2, 1)
                : new Evaluator.IsNthChild(2, 1);
        } else if ("even".equals(arg)) {
            return ofType
                ? new Evaluator.IsNthOfType(2, 0)
                : new Evaluator.IsNthChild(2, 0);
        } else {
            return parseNthChildFormula(last, ofType, arg);
        }
    }

    private Evaluator parseNthChildFormula(boolean last, boolean ofType, String arg) {
        Matcher stepOffsetM = NthStepOffset.matcher(arg);
        Matcher stepM = NthOffset.matcher(arg);

        if (stepOffsetM.matches()) {
            int step = parseStepFromMatcher(stepOffsetM);
            int offset = parseOffsetFromMatcher(stepOffsetM);
            return ofType
                ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
                : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
        } else if (stepM.matches()) {
            int offset = parseOffsetFromMatcher(stepM);
            return ofType
                ? new Evaluator.IsNthOfType(0, offset)
                : new Evaluator.IsNthChild(0, offset);
        } else {
            throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
        }
    }

    private int parseStepFromMatcher(Matcher matcher) {
        String group1 = matcher.group(1);
        String group3 = matcher.group(3);
        if (group3 != null) {
            return Integer.parseInt(group1.replaceFirst("^\\+", ""));
        } else {
            return "-".equals(matcher.group(2)) ? -1 : 1;
        }
    }

    private int parseOffsetFromMatcher(Matcher matcher) {
        String group4 = matcher.group(4);
        return group4 != null ? Integer.parseInt(group4.replaceFirst("^\\+", "")) : 0;
    }