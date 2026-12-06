private boolean wantsNodes() {
    return wantsNodes(this);
}

private boolean wantsNodes(Evaluator evaluator) {
    return evaluator instanceof NodeEvaluator || wantsNodes(evaluator.evaluator());
}

private Evaluator parseSelector() {
    tq.consumeWhitespace();
    char leading = tq.matchesAny(Combinators) ? tq.consume() : 0;
    if (leading != 0) consumeStructuralStep();
    return parseSimpleSequence();
}

private Evaluator parseSimpleSequence() {
    Evaluator first = null;
    tq.consumeWhitespace();

    if (tq.matchesWord() || tq.matches("*|"))
        first = byTag();
    else if (tq.matchChomp('*'))
        first = new Evaluator.AllElements();

    if (first == null)
        first = parseSubclass();

    if (first == null)
        throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());

    return parseRemainingSubclasses(first);
}

private Evaluator parseRemainingSubclasses(Evaluator first) {
    ArrayList<Evaluator> evaluators = new ArrayList<>(4);
    Evaluator next = parseSubclass();
    do {
        evaluators.add(first);
        first = next;
    } while ((next = parseSubclass()) != null);
    return new CombiningEvaluator.And(evaluators);
}

private Evaluator parseSubclass() {
    if (tq.matchChomp('#'))    return byId();
    else if (tq.matchChomp('.'))    return byClass();
    else if (tq.matches('['))       return byAttribute();
    else if (tq.matchChomp("::"))   return parseNodeSelector(); // ::comment etc
    else if (tq.matchChomp(':'))    return parsePseudoSelector();
    else                            return null;
}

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

private Evaluator parseNodeSelector() {
    consumeStructuralStep();
    final String pseudo = tq.consumeCssIdentifier();
    Evaluator nodeType;
    switch (pseudo) {
        case "node":
            nodeType = new NodeEvaluator.InstanceType(Node.class, pseudo);
            break;
        case "leafnode":
            nodeType = new NodeEvaluator.InstanceType(LeafNode.class, pseudo);
            break;
        case "text":
            nodeType = new NodeEvaluator.InstanceType(TextNode.class, pseudo);
            break;
        case "comment":
            nodeType = new NodeEvaluator.InstanceType(Comment.class, pseudo);
            break;
        case "data":
            nodeType = new NodeEvaluator.InstanceType(DataNode.class, pseudo);
            break;
        case "cdata":
            nodeType = new NodeEvaluator.InstanceType(CDataNode.class, pseudo);
            break;
        case "pi":
            nodeType = piSelector();
            break;
        default:
            throw new Selector.SelectorParseException(
                "Could not parse query '%s': unknown node type '::%s'", query, pseudo);
    }

    // nested selectors can enter node context again, e.g. ::comment:not(::text):contains(foo)
    // restore the caller's context even if parsing a subclass throws
    boolean previousNodeContext = inNodeContext;
    inNodeContext = true;
    try {
        return parseRemainingSubclasses(nodeType);
    } finally {
        inNodeContext = previousNodeContext;
    }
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

private Evaluator byId() {
    String id = tq.consumeCssIdentifier();
    Validate.notEmpty(id);
    return new Evaluator.Id(id);
}

private Evaluator byClass() {
    String className = tq.consumeCssIdentifier();
    Validate.notEmpty(className);
    return new Evaluator.Class(className.trim());
}

private Evaluator byTag() {
    String tagName = tq.consumeElementSelector();
    Validate.notEmpty(tagName);

    // namespaces:
    if (tagName.startsWith("*|")) { // namespaces: wildcard match equals(tagName) or ending in ":"+tagName
        String plainTag = tagName.substring(2); // strip *|
        return new CombiningEvaluator.Or(
            new Evaluator.Tag(plainTag),
            new Evaluator.TagEndsWith(":" + plainTag)
        );
    } else if (tagName.endsWith("|*")) { // ns|*
        String ns = tagName.substring(0, tagName.length() - 2) + ":"; // strip |*, to ns:
        return new Evaluator.TagStartsWith(ns);
    } else if (tagName.contains("|")) { // flip "abc|def" to "abc:def"
        tagName = tagName.replace("|", ":");
    }

    return new Evaluator.Tag(tagName);
}

private Evaluator byAttribute() {
    if (!web) return LegacyQueryParser.attribute(tq, query);
    String attribute = peekCssAttribute(query, tq.pos(), true);
    try (TokenQueue css = new TokenQueue(attribute)) {
        Evaluator eval = cssAttribute(css, true);
        consumeAttribute(tq, attribute);
        return eval;
    }
}

private static String peekCssAttribute(String query, int offset, boolean extendedValues) {
    int start = offset + 1;
    char quote = 0;
    int depth = 1;
    for (int pos = start; pos < query.length(); pos++) {
        char c = query.charAt(pos);
        if (c