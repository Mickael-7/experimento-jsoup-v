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
            Matcher stepOffsetM = NthStepOffset.matcher(arg);
            if (stepOffsetM.matches()) {
                String stepStr = stepOffsetM.group(1);
                String offsetStr = stepOffsetM.group(4);
                step = parseNthStep(stepStr);
                offset = parseNthOffset(offsetStr);
            } else {
                Matcher offsetM = NthOffset.matcher(arg);
                if (offsetM.matches()) {
                    step = 1;
                    offset = parseNthOffset(offsetM.group());
                } else {
                    throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
                }
            }
        }

        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
            : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
    }

    private int parseNthStep(String stepStr) {
        if (stepStr == null || stepStr.isEmpty()) {
            return 1;
        }
        if (stepStr.equals("n")) {
            return 1;
        }
        if (stepStr.equals("-n")) {
            return -1;
        }
        return Integer.parseInt(stepStr);
    }

    private int parseNthOffset(String offsetStr) {
        if (offsetStr == null || offsetStr.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(offsetStr);
    }