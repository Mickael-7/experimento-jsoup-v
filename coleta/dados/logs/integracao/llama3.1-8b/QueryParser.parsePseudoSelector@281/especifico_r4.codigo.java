private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
    switch (pseudo) {
        case "lt":
            return parseIndexSelector(SelectorIndex.LessThan);
        case "gt":
            return parseIndexSelector(SelectorIndex.GreaterThan);
        case "eq":
            return parseIndexSelector(SelectorIndex.Equals);
        case "has":
            return parseHasSelector();
        case "is":
            return parseIsSelector();
        case "contains":
            return parseContainsSelector(false);
        case "containsOwn":
            return parseContainsSelector(true);
        case "containsWholeText":
            return parseContainsWholeTextSelector(false);
        case "containsWholeOwnText":
            return parseContainsWholeTextSelector(true);
        case "containsData":
            return parseContainsDataSelector();
        case "matches":
            return parseMatchesSelector(false);
        case "matchesAttr":
            return parseMatchesAttrSelector();
        case "matchesOwn":
            return parseMatchesSelector(true);
        case "matchesWholeText":
            return parseMatchesWholeTextSelector(false);
        case "matchesWholeOwnText":
            return parseMatchesWholeTextSelector(true);
        case "not":
            return parseNotSelector();
        case "nth-child":
            return parseNthChildSelector(false, false);
        case "nth-last-child":
            return parseNthChildSelector(true, false);
        case "nth-of-type":
            return parseNthChildSelector(false, true);
        case "nth-last-of-type":
            return parseNthChildSelector(true, true);
        case "first-child":
            return parseFirstChildSelector();
        case "last-child":
            return parseLastChildSelector();
        case "first-of-type":
            return parseFirstOfTypeSelector();
        case "last-of-type":
            return parseLastOfTypeSelector();
        case "only-child":
            return parseOnlyChildSelector();
        case "only-of-type":
            return parseOnlyOfTypeSelector();
        case "empty":
            return parseEmptySelector();
        case "blank":
            return parseBlankSelector();
        case "scope":
            return parseScopeSelector();
        case "root":
            return parseRootSelector();
        default:
            throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
    }
}

// ...

private Evaluator parseIndexSelector(SelectorIndex index) {
    return parseIndexSelector(index, consumeIndex());
}

private Evaluator parseIndexSelector(SelectorIndex index, int value) {
    return new Evaluator.Index(index, value);
}

private Evaluator parseHasSelector() {
    return parseNested(HasEvaluator::new, ":has(selector) subselect must not be empty");
}

private Evaluator parseIsSelector() {
    return parseNested(StructuralEvaluator.Is::new, ":is(selector) subselect must not be empty");
}

private Evaluator parseContainsSelector(boolean own) {
    return parseContainsSelector(own, consumeParens());
}

private Evaluator parseContainsSelector(boolean own, String text) {
    return own ? new Evaluator.ContainsWholeOwnText(text) : new Evaluator.ContainsWholeText(text);
}

private Evaluator parseContainsWholeTextSelector(boolean own) {
    return parseContainsWholeTextSelector(own, consumeParens());
}

private Evaluator parseContainsWholeTextSelector(boolean own, String text) {
    return own ? new Evaluator.ContainsWholeOwnText(text) : new Evaluator.ContainsWholeText(text);
}

private Evaluator parseContainsDataSelector() {
    return new Evaluator.ContainsData(consumeParens());
}

private Evaluator parseMatchesSelector(boolean own) {
    return parseMatchesSelector(own, consumeRegex(":matches(regex)"));
}

private Evaluator parseMatchesSelector(boolean own, Regex pattern) {
    return own ? new Evaluator.MatchesWholeOwnText(pattern) : new Evaluator.MatchesWholeText(pattern);
}

private Evaluator parseMatchesAttrSelector() {
    return new Evaluator.AttributeWithValueMatching(consumeAttributeName(tq, "*"), Regex.compile(consumeParens()));
}

private Evaluator parseMatchesWholeTextSelector(boolean own) {
    return parseMatchesWholeTextSelector(own, consumeRegex(":matchesWholeText(regex)"));
}

private Evaluator parseMatchesWholeTextSelector(boolean own, Regex pattern) {
    return own ? new Evaluator.MatchesWholeOwnText(pattern) : new Evaluator.MatchesWholeText(pattern);
}

private Evaluator parseNotSelector() {
    return parseNested(StructuralEvaluator.Not::new, ":not(selector) subselect must not be empty");
}

private Evaluator parseNthChildSelector(boolean last, boolean ofType) {
    return parseNthChildSelector(last, ofType, consumeParens());
}

private Evaluator parseNthChildSelector(boolean last, boolean ofType, String arg) {
    return ofType ? (last ? new Evaluator.IsNthLastOfType(parseNthChildIndex(arg)) : new Evaluator.IsNthOfType(parseNthChildIndex(arg)))
                 : (last ? new Evaluator.IsNthLastChild(parseNthChildIndex(arg)) : new Evaluator.IsNthChild(parseNthChildIndex(arg)));
}

private int parseNthChildIndex(String arg) {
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
    return step == 0 ? offset : step;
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
    return new NodeEvaluator.BlankValue();
}

private Evaluator parseBlankSelector() {
    return new Evaluator.Blank();
}

private Evaluator parseScopeSelector() {
    return new Evaluator.IsScope();
}

private Evaluator parseRootSelector() {
    return new Evaluator.IsRoot();
}

// ...

private Evaluator parseIndexSelector(SelectorIndex index);
private Evaluator parseIndexSelector(SelectorIndex index, int value);
private Evaluator parseHasSelector();
private Evaluator parseIsSelector();
private Evaluator parseContainsSelector(boolean own);
private Evaluator parseContainsSelector(boolean own, String text);
private Evaluator parseContainsWholeTextSelector(boolean own);
private Evaluator parseContainsWholeTextSelector(boolean own, String text);
private Evaluator parseContainsDataSelector();
private Evaluator parseMatchesSelector(boolean own);
private Evaluator parseMatchesSelector(boolean own, Regex pattern);
private Evaluator parseMatchesAttrSelector();
private Evaluator parseMatchesWholeTextSelector(boolean own);
private Evaluator parseMatchesWholeTextSelector(boolean own, Regex pattern);
private Evaluator parseNotSelector();
private Evaluator parseNthChildSelector(boolean last, boolean ofType);
private Evaluator parseNthChildSelector(boolean last, boolean ofType, String arg);
private int parseNthChildIndex(String arg);
private Evaluator parseFirstChildSelector();
private Evaluator parseLastChildSelector();
private Evaluator parseFirstOfTypeSelector();
private Evaluator parseLastOfTypeSelector();
private Evaluator parseOnlyChildSelector();
private Evaluator parseOnlyOfTypeSelector();
private Evaluator parseEmptySelector();
private Evaluator parseBlankSelector();
private Evaluator parseScopeSelector();
private Evaluator parseRootSelector();