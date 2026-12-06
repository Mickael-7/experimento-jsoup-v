private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
    Validate.notEmpty(pseudo, "Pseudo-class expected");

    switch (pseudo) {
        case "lt":
            return parseIndexSelector(SelectorParser.LT, true);
        case "gt":
            return parseIndexSelector(SelectorParser.GT, false);
        case "eq":
            return parseIndexSelector(SelectorParser.EQ, true);
        case "has":
            return has();
        case "is":
            return is();
        case "contains":
            return contains(false);
        case "containsOwn":
            return contains(true);
        case "containsWholeText":
            return containsWholeText(false);
        case "containsWholeOwnText":
            return containsWholeText(true);
        case "containsData":
            return containsData();
        case "matches":
            return matches(false);
        case "matchesAttr":
            return matchesAttr();
        case "matchesOwn":
            return matches(true);
        case "matchesWholeText":
            return matchesWholeText(false);
        case "matchesWholeOwnText":
            return matchesWholeText(true);
        case "not":
            return not();
        case "nth-child":
            return cssNthChild(false, false);
        case "nth-last-child":
            return cssNthChild(true, false);
        case "nth-of-type":
            return cssNthChild(false, true);
        case "nth-last-of-type":
            return cssNthChild(true, true);
        case "first-child":
            return new Evaluator.IsFirstChild();
        case "last-child":
            return new Evaluator.IsLastChild();
        case "first-of-type":
            return new Evaluator.IsFirstOfType();
        case "last-of-type":
            return new Evaluator.IsLastOfType();
        case "only-child":
            return new Evaluator.IsOnlyChild();
        case "only-of-type":
            return new Evaluator.IsOnlyOfType();
        case "empty":
            return new Evaluator.IsEmpty();
        case "blank":
            return new NodeEvaluator.BlankValue();
        case "scope":
            return new Evaluator.IsScope();
        case "root":
            return new Evaluator.IsRoot();
        case "matchText":
            throw new Selector.SelectorParseException(":matchText is no longer supported. Use Element#selectNodes(String, Class) with selector ::text and class TextNode instead."); // todo remove this in 1.25.1
        default:
            throw new Selector.SelectorParseException("Could not parse query '%s': unknown pseudo-class '%s'", query, pseudo);
    }
}

private enum SelectorParser {
    LT,
    GT,
    EQ
}

private Evaluator parseIndexSelector(SelectorParser selector, boolean isLessThan) {
    int index = consumeIndex();
    return isLessThan
        ? new Evaluator.IndexLessThan(index)
        : new Evaluator.IndexGreaterThan(index);
}