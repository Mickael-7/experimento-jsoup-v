private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
    Validate.isTrue(pseudo.equals("lt") || pseudo.equals("gt") || pseudo.equals("eq") ||
                     pseudo.equals("has") || pseudo.equals("is") || pseudo.equals("contains") ||
                     pseudo.equals("containsOwn") || pseudo.equals("containsWholeText") ||
                     pseudo.equals("containsWholeOwnText") || pseudo.equals("containsData") ||
                     pseudo.equals("matches") || pseudo.equals("matchesAttr") ||
                     pseudo.equals("matchesOwn") || pseudo.equals("matchesWholeText") ||
                     pseudo.equals("matchesWholeOwnText") || pseudo.equals("not") ||
                     pseudo.equals("nth-child") || pseudo.equals("nth-last-child") ||
                     pseudo.equals("nth-of-type") || pseudo.equals("nth-last-of-type") ||
                     pseudo.equals("first-child") || pseudo.equals("last-child") ||
                     pseudo.equals("first-of-type") || pseudo.equals("last-of-type") ||
                     pseudo.equals("only-child") || pseudo.equals("only-of-type") ||
                     pseudo.equals("empty") || pseudo.equals("blank") || pseudo.equals("scope") ||
                     pseudo.equals("root"), "Expected pseudo selector (lt, gt, eq, has, is, ...)");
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
        default -> throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
    };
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