    private Evaluator cssNthChild(boolean last, boolean ofType) {
        String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens()));
        int step = 0;
        int offset = 0;
        boolean isOdd = false;
        boolean isEven = false;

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

        if (isOdd || isEven) {
            return ofType
                ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
                : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
        } else {
            return ofType
                ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
                : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
        }
    }

    private int parseNthStep(String arg) {
        Matcher stepMatcher = NthStepOffset.matcher(arg);
        if (stepMatcher.matches()) {
            String stepPart = stepMatcher.group(1);
            if (stepPart != null && !stepPart.isEmpty()) {
                return Integer.parseInt(stepPart.replaceFirst("^\\+", ""));
            } else {
                return stepMatcher.group(2) != null && stepMatcher.group(2).equals("-") ? -1 : 1;
            }
        }
        return 0;
    }

    private int parseNthOffset(String arg) {
        Matcher offsetMatcher = NthOffset.matcher(arg);
        if (offsetMatcher.matches()) {
            String offsetPart = offsetMatcher.group();
            return Integer.parseInt(offsetPart.replaceFirst("^\\+", ""));
        }
        return 0;
    }