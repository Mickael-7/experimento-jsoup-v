private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
    return switch (pseudo) {
        case "lt" -> new Evaluator.IndexLessThan(consumeIndex());
        case "gt" -> new Evaluator.IndexGreaterThan(consumeIndex());
        case "eq" -> new Evaluator.IndexEquals(consumeIndex());
        case "has" -> has();
        case "is" -> is();
        case "contains" -> contains(false);
        case "containsOwn" -> contains(true);
        case "containsWholeText" -> containsWholeText(false);
        case "containsWholeOwnText" -> containsWholeText(true);
        case "containsData" -> containsData();
        case "matches" -> matches(false);
        case "matchesAttr" -> matchesAttr();
        case "matchesOwn" -> matches(true);
        case "matchesWholeText" -> matchesWholeText(false);
        case "matchesWholeOwnText" -> matchesWholeText(true);
        case "not" -> not();
        case "nth-child" -> cssNthChild(false, false);
        case "nth-last-child" -> cssNthChild(true, false);
        case "nth-of-type" -> cssNthChild(false, true);
        case "nth-last-of-type" -> cssNthChild(true, true);
        case "first-child" -> new Evaluator.IsFirstChild();
        case "last-child" -> new Evaluator.IsLastChild();
        case "first-of-type" -> new Evaluator.IsFirstOfType();
        case "last-of-type" -> new Evaluator.IsLastOfType();
        case "only-child" -> new Evaluator.IsOnlyChild();
        case "only-of-type" -> new Evaluator.IsOnlyOfType();
        case "empty" -> new Evaluator.IsEmpty();
        case "blank" -> new NodeEvaluator.BlankValue();
        case "scope" -> new Evaluator.IsScope();
        case "root" -> new Evaluator.IsRoot();
        case "matchText" -> throw new Selector.SelectorParseException(":matchText is no longer supported. Use Element#selectNodes(String, Class) with selector ::text and class TextNode instead."); // todo remove this in 1.25.1
        default -> {
            throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
        }
    };
}

private static final class AttributeValue {
    final String value;
    final CaseSensitivity flag;

    AttributeValue(String value, CaseSensitivity flag) {
        this.value = value;
        this.flag = flag;
    }
}

static Evaluator matchesAttr() {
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

private Evaluator has() {
    String err = ":has() must have a selector";
    SelectorGroup group = parseNestedSelectorGroup(err);
    return new HasEvaluator(group.toString(), planTraversals(group));
}

private List<Traversal> planTraversals(SelectorGroup group) {
    List<Traversal> traversals = new ArrayList<>();
    ArrayList<Evaluator> alternatives = new ArrayList<>();
    boolean startsAtSibling = false, descend = false, nextSiblingOnly = false;
    for (ComplexSelector selector : group.selectors) {
        char leading = selector.leadingCombinator;
        boolean siblings = leading == '+' || leading == '~';
        boolean trees = selector.compounds.size() > 1 || !siblings && leading != '>';
        boolean nextOnly = leading == '+' && !selector.wantsNodes() &&
            !selector.combinators.contains('+') && !selector.combinators.contains('~');
        if (!alternatives.isEmpty() &&
            (siblings != startsAtSibling || trees != descend || nextOnly != nextSiblingOnly)) {
            traversals.add(new Traversal(alternatives, startsAtSibling, descend, nextSiblingOnly));
            alternatives = new ArrayList<>();
        }
        alternatives.add(selector.relativeEvaluator());
        startsAtSibling = siblings;
        descend = trees;
        nextSiblingOnly = nextOnly;
    }
    traversals.add(new Traversal(alternatives, startsAtSibling, descend, nextSiblingOnly));
    return traversals;
}

private Evaluator is() {
    return parseNested(StructuralEvaluator.Is::new, ":is() must have a selector");
}

private Evaluator parseNested(Function<Evaluator, Evaluator> func, String err) {
    return func.apply(parseNestedSelectorGroup(err).evaluator());
}

private SelectorGroup parseNestedSelectorGroup(String err) {
    Validate.isTrue(tq.matchChomp('('), err);
    tq.consumeWhitespace();
    Validate.isTrue(!tq.isEmpty() && !tq.matches(')'), err);
    consumeStructuralStep();
    SelectorGroup group = parseSelectorGroup();
    Validate.isTrue(tq.matchChomp(')'), err);
    return group;
}

private void consumeStructuralStep() {
    Validate.isTrue(++complexity <= MaxQueryComplexity, "Query complexity exceeds maximum of " + MaxQueryComplexity);
}

static Evaluator contains(boolean own) {
    String query = own ? ":containsOwn" : ":contains";
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, query + "(text) query must not be empty");

    if (inNodeContext)
        return new NodeEvaluator.ContainsValue(searchText);

    return own
        ? new Evaluator.ContainsOwnText(searchText)
        : new Evaluator.ContainsText(searchText);
}

static Evaluator containsWholeText(boolean own) {
    String query = own ? ":containsWholeOwnText" : ":containsWholeText";
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, query + "(text) query must not be empty");
    return own
        ? new Evaluator.ContainsWholeOwnText(searchText)
        : new Evaluator.ContainsWholeText(searchText);
}

static Evaluator containsData() {
    String searchText = TokenQueue.unescape(consumeParens());
    Validate.notEmpty(searchText, ":containsData(text) query must not be empty");
    return new Evaluator.ContainsData(searchText);
}

static Evaluator matches(boolean own) {
    String query = own ? ":matchesOwn" : ":matches";
    Regex pattern = consumeRegex(query);

    if (inNodeContext)
        return new NodeEvaluator.MatchesValue(pattern);

    return own
        ? new Evaluator.MatchesOwn(pattern)
        : new Evaluator.Matches(pattern);
}

static Evaluator matchesWholeText(boolean own) {
    String query = own ? ":matchesWholeOwnText" : ":matchesWholeText";
    Regex pattern = consumeRegex(query);
    return own
        ? new Evaluator.MatchesWholeOwnText(pattern)
        : new Evaluator.MatchesWholeText(pattern);
}

static Regex consumeRegex(String pseudo) {
    String regex = consumeParens();
    Validate.notEmpty(regex, pseudo + "(regex) query must not be empty");
    return Regex.compile(regex);
}