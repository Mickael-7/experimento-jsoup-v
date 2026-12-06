private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
    Validate.notEmpty(pseudo);

    switch (pseudo) {
        case "lt":
            return parseIndexSelector(LessThan::new);
        case "gt":
            return parseIndexSelector(GreaterThan::new);
        case "eq":
            return parseIndexSelector(Equal::new);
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
        case "matchText": {
            throw new Selector.SelectorParseException(":matchText is no longer supported. Use Element#selectNodes(String, Class) with selector ::text and class TextNode instead."); // todo remove this in 1.25.1
        }
        default:
            throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
    }
}

private Evaluator parseIndexSelector(IndexSelectorFactory factory) {
    int index = consumeIndex();
    Validate.isTrue(index >= 0, "Index must be non-negative");

    return new IndexSelector(factory.create(index));
}

private Evaluator parseHasSelector() {
    return parseNested(HasEvaluator::new, ":has(selector) subselect must not be empty");
}

private Evaluator parseIsSelector() {
    return parseNested(StructuralEvaluator.Is::new, ":is(selector) subselect must not be empty");
}

private Evaluator parseContainsSelector(boolean own) {
    return parseContainsSelector(own, false);
}

private Evaluator parseContainsSelector(boolean own, boolean wholeText) {
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, own ? ":containsOwn(text) query must not be empty" : ":contains(text) query must not be empty");

    if (inNodeContext)
        return new NodeEvaluator.ContainsValue(searchText);

    return own
        ? new Evaluator.ContainsOwnText(searchText)
        : new Evaluator.ContainsText(searchText);
}

private Evaluator parseContainsWholeTextSelector(boolean own) {
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, own ? ":containsWholeOwnText(text) query must not be empty" : ":containsWholeText(text) query must not be empty");

    if (inNodeContext)
        return new NodeEvaluator.ContainsValue(searchText);

    return own
        ? new Evaluator.ContainsWholeOwnText(searchText)
        : new Evaluator.ContainsWholeText(searchText);
}

private Evaluator parseContainsDataSelector() {
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, ":containsData(text) query must not be empty");

    if (inNodeContext)
        return new NodeEvaluator.ContainsValue(searchText);

    return new Evaluator.ContainsData(searchText);
}

private Evaluator parseMatchesSelector(boolean own) {
    String query = own ? ":matchesOwn(regex) query must not be empty" : ":matches(regex) query must not be empty";
    Regex pattern = consumeRegex(query);

    if (inNodeContext)
        return new NodeEvaluator.MatchesValue(pattern);

    return own
        ? new Evaluator.MatchesOwn(pattern)
        : new Evaluator.Matches(pattern);
}

private Evaluator parseMatchesAttrSelector() {
    String regex = consumeParens();
    Validate.notEmpty(regex, ":matchesAttr(regex) query must not be empty");
    return new Evaluator.AttributeWithValueMatching("#", Regex.compile(regex));
}

private Evaluator parseMatchesWholeTextSelector(boolean own) {
    String query = own ? ":matchesWholeOwnText(regex) query must not be empty" : ":matchesWholeText(regex) query must not be empty";
    Regex pattern = consumeRegex(query);

    return own
        ? new Evaluator.MatchesWholeOwnText(pattern)
        : new Evaluator.MatchesWholeText(pattern);
}

private Evaluator parseNotSelector() {
    return parseNested(StructuralEvaluator.Not::new, ":not(selector) subselect must not be empty");
}

private Evaluator parseNthChildSelector(boolean last, boolean ofType) {
    return ofType
        ? (last ? new Evaluator.IsNthLastOfType(parseIndex(), parseOffset()) : new Evaluator.IsNthOfType(parseIndex(), parseOffset()))
        : (last ? new Evaluator.IsNthLastChild(parseIndex(), parseOffset()) : new Evaluator.IsNthChild(parseIndex(), parseOffset()));
}

private int parseIndex() {
    int index = consumeIndex();
    Validate.isTrue(index >= 0, "Index must be non-negative");
    return index;
}

private int parseOffset() {
    String offset = consumeParens().trim();
    Validate.isTrue(StringUtil.isNumeric(offset), "Offset must be numeric");
    return Integer.parseInt(offset);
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
    return new NodeEvaluator.BlankValue();
}

private Evaluator parseScopeSelector() {
    return new Evaluator.IsScope();
}

private Evaluator parseRootSelector() {
    return new Evaluator.IsRoot();
}

private static class IndexSelectorFactory {
    private final int index;

    IndexSelectorFactory(int index) {
        this.index = index;
    }

    IndexSelector create() {
        return new IndexSelector(index);
    }
}

private interface IndexSelectorFactory {
    IndexSelector create();
}

private class IndexSelector {
    private final int index;

    IndexSelector(int index) {
        this.index = index;
    }

    // métodos...
}

private Evaluator parseNested(Function<Evaluator, Evaluator> func, String err) {
    Validate.isTrue(tq.matchChomp('('), err);
    tq.consumeWhitespace();
    Validate.isTrue(!tq.isEmpty() && !tq.matches(')'), err);
    consumeStructuralStep();
    SelectorGroup group = parseSelectorGroup();
    Validate.isTrue(tq.matchChomp(')'), err);
    return func.apply(group.evaluator());
}

private SelectorGroup parseSelectorGroup() {
    List<ComplexSelector> selectors = new ArrayList<>();
    do {
        selectors.add(parseSelector());
    } while (tq.matchChomp(','));
    return new SelectorGroup(selectors);
}

private ComplexSelector parseSelector() {
    tq.consumeWhitespace();
    char leading = tq.matchesAny(Combinators) ? tq.consume() : 0;
    if (leading != 0) consumeStructuralStep();
    List<Evaluator> compounds = Collections.singletonList(parseSimpleSequence());
    List<Character> combinators = Collections.emptyList();
    while (true) {
        char combinator = tq.consumeWhitespace() ? ' ' : 0;
        if (tq.matchesAny(Combinators)) combinator = tq.consume();
        else if (tq.matchesAny(SequenceEnders) || tq.isEmpty()) break;
        if (combinator == 0) break;
        consumeStructuralStep();
        if (combinators.isEmpty()) {
            compounds = new ArrayList<>(compounds);
            combinators = new ArrayList<>();
        }
        combinators.add(combinator);
        compounds.add(parseSimpleSequence());
    }
    return new ComplexSelector(compounds, combinators, leading);
}

private Evaluator parseSimpleSequence() {
    Evaluator first = null;
    tq.consumeWhitespace();

    // one optional type selector
    if (tq.matchesWord() || tq.matches("*|"))
        first = byTag();
    else if (tq.matchChomp('*'))