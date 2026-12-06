private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();

    if (pseudo.equals("lt")) {
        return parseIndexSelector(true);
    } else if (pseudo.equals("gt")) {
        return parseIndexSelector(false);
    } else if (pseudo.equals("eq")) {
        return parseIndexSelector(true);
    } else if (pseudo.equals("has")) {
        return parseHasSelector();
    } else if (pseudo.equals("is")) {
        return parseIsSelector();
    } else if (pseudo.equals("contains")) {
        return parseContainsSelector(false);
    } else if (pseudo.equals("containsOwn")) {
        return parseContainsSelector(true);
    } else if (pseudo.equals("containsWholeText")) {
        return parseContainsWholeTextSelector(false);
    } else if (pseudo.equals("containsWholeOwnText")) {
        return parseContainsWholeTextSelector(true);
    } else if (pseudo.equals("containsData")) {
        return parseContainsDataSelector();
    } else if (pseudo.equals("matches")) {
        return parseMatchesSelector(false);
    } else if (pseudo.equals("matchesAttr")) {
        return parseMatchesAttrSelector();
    } else if (pseudo.equals("matchesOwn")) {
        return parseMatchesSelector(true);
    } else if (pseudo.equals("matchesWholeText")) {
        return parseMatchesWholeTextSelector(false);
    } else if (pseudo.equals("matchesWholeOwnText")) {
        return parseMatchesWholeTextSelector(true);
    } else if (pseudo.equals("not")) {
        return parseNotSelector();
    } else if (pseudo.equals("nth-child")) {
        return parseNthChildSelector(false, false);
    } else if (pseudo.equals("nth-last-child")) {
        return parseNthChildSelector(true, false);
    } else if (pseudo.equals("nth-of-type")) {
        return parseNthChildSelector(false, true);
    } else if (pseudo.equals("nth-last-of-type")) {
        return parseNthChildSelector(true, true);
    } else if (pseudo.equals("first-child")) {
        return parseFirstChildSelector();
    } else if (pseudo.equals("last-child")) {
        return parseLastChildSelector();
    } else if (pseudo.equals("first-of-type")) {
        return parseFirstOfTypeSelector();
    } else if (pseudo.equals("last-of-type")) {
        return parseLastOfTypeSelector();
    } else if (pseudo.equals("only-child")) {
        return parseOnlyChildSelector();
    } else if (pseudo.equals("only-of-type")) {
        return parseOnlyOfTypeSelector();
    } else if (pseudo.equals("empty")) {
        return parseEmptySelector();
    } else if (pseudo.equals("blank")) {
        return parseBlankSelector();
    } else if (pseudo.equals("scope")) {
        return parseScopeSelector();
    } else if (pseudo.equals("root")) {
        return parseRootSelector();
    } else {
        throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
    }
}

private Evaluator parseIndexSelector(boolean equals) {
    int index = consumeIndex();
    return equals ? new Evaluator.IndexEquals(index) : (index < 0 ? new Evaluator.IndexLessThan(index) : new Evaluator.IndexGreaterThan(index));
}

private Evaluator parseHasSelector() {
    String err = ":has() must have a selector";
    SelectorGroup group = parseNestedSelectorGroup(err);
    return new HasEvaluator(group.toString(), planTraversals(group));
}

private Evaluator parseIsSelector() {
    return parseNested(StructuralEvaluator.Is::new, ":is() must have a selector");
}

private Evaluator parseContainsSelector(boolean own) {
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, ":contains" + (own ? "Own" : "") + "(text) query must not be empty");
    return own
        ? new Evaluator.ContainsOwnText(searchText)
        : new Evaluator.ContainsText(searchText);
}

private Evaluator parseContainsWholeTextSelector(boolean own) {
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, ":containsWhole" + (own ? "Own" : "") + "Text(text) query must not be empty");
    return own
        ? new Evaluator.ContainsWholeOwnText(searchText)
        : new Evaluator.ContainsWholeText(searchText);
}

private Evaluator parseContainsDataSelector() {
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, ":containsData(text) query must not be empty");
    return new Evaluator.ContainsData(searchText);
}

private Evaluator parseMatchesSelector(boolean own) {
    String query = own ? ":matchesOwn" : ":matches";
    Regex pattern = consumeRegex(query);

    if (inNodeContext)
        return new NodeEvaluator.MatchesValue(pattern);

    return own
        ? new Evaluator.MatchesOwn(pattern)
        : new Evaluator.Matches(pattern);
}

private Evaluator parseMatchesAttrSelector() {
    Validate.isTrue(tq.matchChomp('('), ":matchesAttr requires an attribute name and regex");
    tq.consumeWhitespace();
    String key = consumeAttributeName(tq, tq.consumeCssIdentifier());
    tq.consumeWhitespace();
    Validate.isTrue(tq.matchChomp(','), ":matchesAttr requires an attribute name and regex");
    tq.consumeWhitespace();
    String pattern = tq.chompBalancedRemainder('(', ')');
    Validate.notEmpty(pattern, ":matchesAttr requires a regex");
    return new Evaluator.AttributeWithValueMatching(key, Regex.compile(pattern));
}

private Evaluator parseMatchesWholeTextSelector(boolean own) {
    String query = own ? ":matchesWholeOwnText" : ":matchesWholeText";
    Regex pattern = consumeRegex(query);
    return own
        ? new Evaluator.MatchesWholeOwnText(pattern)
        : new Evaluator.MatchesWholeText(pattern);
}

private Evaluator parseNotSelector() {
    return parseNested(StructuralEvaluator.Not::new, ":not(selector) subselect must not be empty");
}

private Evaluator parseNthChildSelector(boolean last, boolean ofType) {
    String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens())); // arg is like "odd", or "-n+2", within nth-child(odd)
    final int step, offset;
    if ("odd".equals(arg)) {
        step = 2;
        offset = 1;
    } else if ("even".equals(arg)) {
        step = 2;
        offset = 0;
    } else {
        Matcher stepOffsetM, stepM;
        if ((stepOffsetM = NthStepOffset.matcher(arg)).matches()) {
            if (stepOffsetM.group(3) != null) // has digits, like 3n+2 or -3n+2
                step = Integer.parseInt(stepOffsetM.group(1).replaceFirst("^\\+", ""));
            else // no digits, might be like n+2, or -n+2. if group(2) == "-", it’s -1;
                step = "-".equals(stepOffsetM.group(2)) ? -1 : 1;
            offset =
                stepOffsetM.group(4) != null ? Integer.parseInt(stepOffsetM.group(4).replaceFirst("^\\+", "")) : 0;
        } else if ((stepM = NthOffset.matcher(arg)).matches()) {
            step = 0;
            offset = Integer.parseInt(stepM.group().replaceFirst("^\\+", ""));
        } else {
            throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
        }
    }

    return ofType
        ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
        : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
}

private Evaluator parseFirstChildSelector() {
    return new Evaluator.IsFirstChild();
}

private Evaluator parseLastChildSelector() {
    return new Evaluator.IsLastChild();
}

private Evaluator parseFirstOfTypeSelector() {
    return new Evaluator.IsFirstOfType();
}

private Evaluator parseLastOfTypeSelector() {
    return new Evaluator.IsLastOfType();
}

private Evaluator parseOnlyChildSelector() {
    return new Evaluator.IsOnlyChild();
}

private Evaluator parseOnlyOfTypeSelector() {
    return new Evaluator.IsOnlyOfType();
}

private Evaluator parseEmptySelector() {
    return new Evaluator.IsEmpty();
}

private Evaluator parseBlankSelector() {
    return new NodeEvaluator.BlankValue();
}

private Evaluator parseScopeSelector() {
    return new Evaluator.IsScope();
}

private Evaluator parseRootSelector() {
    return new Evaluator.IsRoot();
}