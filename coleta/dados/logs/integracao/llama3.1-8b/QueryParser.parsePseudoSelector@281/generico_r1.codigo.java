Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
    Validate.isTrue(tq.matchChomp(':'), ": must be followed by a pseudo-class name");
    Validate.isTrue(tq.matchesWord() || tq.matches("*|"), ": must be followed by a pseudo-class name");
    Validate.isTrue(tq.matchChomp('('), ": pseudo-class must have a selector");

    return parseNestedPseudo(pseudo);
}

private Evaluator parseNestedPseudo(String pseudo) {
    switch (pseudo) {
        case "lt":
            return new Evaluator.IndexLessThan(consumeIndex());
        case "gt":
            return new Evaluator.IndexGreaterThan(consumeIndex());
        case "eq":
            return new Evaluator.IndexEquals(consumeIndex());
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
        default:
            throw new Selector.SelectorParseException("Unknown pseudo-class: " + pseudo);
    }
}