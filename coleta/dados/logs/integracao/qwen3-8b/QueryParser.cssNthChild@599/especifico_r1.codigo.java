    private Evaluator cssNthChild(boolean last, boolean ofType) {
        String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens())); // arg is like "odd", or "-n+2", within nth-child(odd)
        return parseNthChildArgument(arg, last, ofType);
    }

    private Evaluator parseNthChildArgument(String arg, boolean last, boolean ofType) {
        int step, offset;
        if ("odd".equals(arg)) {
            step = 2;
            offset = 1;
        } else if ("even".equals(arg)) {
            step = 2;
            offset = 0;
        } else {
            step = 0;
            offset = 0;
            Matcher stepOffsetM = NthStepOffset.matcher(arg);
            if (stepOffsetM.matches()) {
                String stepStr = stepOffsetM.group(1);
                String offsetStr = stepOffsetM.group(4);
                if (stepStr != null && !stepStr.isEmpty()) {
                    step = parseStepValue(stepStr);
                } else {
                    step = 1;
                }
                if (offsetStr != null && !offsetStr.isEmpty()) {
                    offset = parseOffsetValue(offsetStr);
                }
            } else {
                Matcher stepM = NthOffset.matcher(arg);
                if (stepM.matches()) {
                    step = 0;
                    offset = parseOffsetValue(stepM.group());
                } else {
                    throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
                }
            }
        }
        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
            : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
    }

    private int parseStepValue(String stepStr) {
        String stepValue = stepStr.replaceFirst("^\\+", "");
        return Integer.parseInt(stepValue);
    }

    private int parseOffsetValue(String offsetStr) {
        String offsetValue = offsetStr.replaceFirst("^\\+", "");
        return Integer.parseInt(offsetValue);
    }