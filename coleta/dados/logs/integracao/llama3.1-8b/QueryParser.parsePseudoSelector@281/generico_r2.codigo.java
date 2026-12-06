private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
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
        case "matchText": {
            throw new Selector.SelectorParseException(":matchText is no longer supported. Use Element#selectNodes(String, Class) with selector ::text and class TextNode instead."); // todo remove this in 1.25.1
        }
        default:
            throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
    }
}

private Evaluator contains(boolean own) {
    String query = own ? ":containsOwn" : ":contains";
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, query + "(text) query must not be empty");

    if (inNodeContext)
        return new NodeEvaluator.ContainsValue(searchText);

    return own
        ? new Evaluator.ContainsOwnText(searchText)
        : new Evaluator.ContainsText(searchText);
}

private Evaluator containsWholeText(boolean own) {
    String query = own ? ":containsWholeOwnText" : ":containsWholeText";
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, query + "(text) query must not be empty");
    return own
        ? new Evaluator.ContainsWholeOwnText(searchText)
        : new Evaluator.ContainsWholeText(searchText);
}

private Evaluator containsData() {
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, ":containsData(text) query must not be empty");
    return new Evaluator.ContainsData(searchText);
}

private Evaluator matches(boolean own) {
    String query = own ? ":matchesOwn" : ":matches";
    Regex pattern = consumeRegex(query);

    if (inNodeContext)
        return new NodeEvaluator.MatchesValue(pattern);

    return own
        ? new Evaluator.MatchesOwn(pattern)
        : new Evaluator.Matches(pattern);
}

private Evaluator matchesWholeText(boolean own) {
    String query = own ? ":matchesWholeOwnText" : ":matchesWholeText";
    Regex pattern = consumeRegex(query);
    return own
        ? new Evaluator.MatchesWholeOwnText(pattern)
        : new Evaluator.MatchesWholeText(pattern);
}

private Regex consumeRegex(String pseudo) {
    String regex = consumeParens();
    Validate.notEmpty(regex, pseudo + "(regex) query must not be empty");
    return Regex.compile(regex);
}