    private Evaluator cssNthChild(boolean last, boolean ofType) {
        String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens()));
        int step = 0;
        int offset = 0;

        if ("odd".equals(arg)) {
            step = 2;
            offset = 1;
        } else if ("even".equals(arg)) {
            step = 2;
            offset = 0;
        } else {
            step = parseNthStep(arg);
            offset = parseNthOffset(arg);
        }

        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
            : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
    }

    private int parseNthStep(String arg) {
        Matcher stepOffsetM = NthStepOffset.matcher(arg);
        if (stepOffsetM.matches()) {
            String stepPart = stepOffsetM.group(1);
            if (stepPart != null && !stepPart.isEmpty()) {
                return Integer.parseInt(stepPart.replaceFirst("^\\+", ""));
            } else {
                return "-".equals(stepOffsetM.group(2)) ? -1 : 1;
            }
        }
        return 0;
    }

    private int parseNthOffset(String arg) {
        Matcher stepM = NthOffset.matcher(arg);
        if (stepM.matches()) {
            String offsetPart = stepM.group();
            return Integer.parseInt(offsetPart.replaceFirst("^\\+", ""));
        }
        return 0;
    }