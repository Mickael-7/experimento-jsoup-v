    private Evaluator cssNthChild(boolean last, boolean ofType) {
        String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens()));
        return parseNthChildArgument(last, ofType, arg);
    }

    private Evaluator parseNthChildArgument(boolean last, boolean ofType, String arg) {
        if ("odd".equals(arg)) {
            return ofType
                ? (last ? new Evaluator.IsNthLastOfType(2, 1) : new Evaluator.IsNthOfType(2, 1))
                : (last ? new Evaluator.IsNthLastChild(2, 1) : new Evaluator.IsNthChild(2, 1));
        } else if ("even".equals(arg)) {
            return ofType
                ? (last ? new Evaluator.IsNthLastOfType(2, 0) : new Evaluator.IsNthOfType(2, 0))
                : (last ? new Evaluator.IsNthLastChild(2, 0) : new Evaluator.IsNthChild(2, 0));
        } else {
            return parseNthChildFormula(last, ofType, arg);
        }
    }

    private Evaluator parseNthChildFormula(boolean last, boolean ofType, String arg) {
        Matcher stepOffsetM = NthStepOffset.matcher(arg);
        Matcher stepM = NthOffset.matcher(arg);
        int step = 0;
        int offset = 0;

        if (stepOffsetM.matches()) {
            String stepStr = stepOffsetM.group(1);
            String offsetStr = stepOffsetM.group(4);
            step = parseStepValue(stepStr);
            offset = parseOffsetValue(offsetStr);
        } else if (stepM.matches()) {
            step = 0;
            offset = parseOffsetValue(stepM.group());
        } else {
            throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
        }

        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
            : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
    }

    private int parseStepValue(String stepStr) {
        if (stepStr == null || stepStr.isEmpty()) {
            return 1;
        }
        return Integer.parseInt(stepStr.replaceFirst("^\\+", ""));
    }

    private int parseOffsetValue(String offsetStr) {
        if (offsetStr == null || offsetStr.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(offsetStr.replaceFirst("^\\+", ""));
    }