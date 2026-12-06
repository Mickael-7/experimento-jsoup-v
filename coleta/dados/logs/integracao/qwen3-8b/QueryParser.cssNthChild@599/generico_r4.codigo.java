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
                if (stepStr != null && !stepStr.isEmpty()) {
                    step = Integer.parseInt(stepStr.replaceFirst("^\\+", ""));
                } else {
                    step = "-".equals(stepOffsetM.group(2)) ? -1 : 1;
                }
                offset = offsetStr != null ? Integer.parseInt(offsetStr.replaceFirst("^\\+", "")) : 0;
            } else {
                Matcher stepM = NthOffset.matcher(arg);
                if (stepM.matches()) {
                    step = 0;
                    offset = Integer.parseInt(stepM.group().replaceFirst("^\\+", ""));
                } else {
                    throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
                }
            }
        }

        return ofType
            ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
            : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
    }