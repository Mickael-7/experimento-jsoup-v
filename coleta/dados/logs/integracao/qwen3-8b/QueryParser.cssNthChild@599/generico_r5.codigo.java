    private Evaluator cssNthChild(boolean last, boolean ofType) {
        String arg = trimAsciiWhitespace(consumeParens());
        int step, offset;
        boolean isOdd = "odd".equals(arg);
        boolean isEven = "even".equals(arg);

        if (isOdd) {
            step = 2;
            offset = 1;
        } else if (isEven) {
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
        Matcher stepMatcher = NthStepOffset.matcher(arg);
        if (stepMatcher.matches()) {
            String stepStr = stepMatcher.group(3);
            if (stepStr != null) {
                return Integer.parseInt(stepStr.replaceFirst("^\\+", ""));
            } else {
                return stepMatcher.group(2) != null && stepMatcher.group(2).equals("-") ? -1 : 1;
            }
        }
        return 0;
    }

    private int parseNthOffset(String arg) {
        Matcher offsetMatcher = NthOffset.matcher(arg);
        if (offsetMatcher.matches()) {
            return Integer.parseInt(offsetMatcher.group().replaceFirst("^\\+", ""));
        }
        return 0;
    }