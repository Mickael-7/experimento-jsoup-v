private Evaluator parseSelector() {
    tq.consumeWhitespace();
    char leading = tq.matchesAny(Combinators) ? tq.consume() : 0;
    return parseSelectorWithOptionalLeadingCombinator(leading);
}

private Evaluator parseSelectorWithOptionalLeadingCombinator(char leading) {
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
    // SimpleSequence ::= TypeSelector? ( Hash | Class | Attribute | Pseudo )*
    Evaluator first = null;
    tq.consumeWhitespace();

    // one optional type selector
    if (tq.matchesWord() || tq.matches("*|"))
        first = byTag();
    else if (tq.matchChomp('*'))
        first = new Evaluator.AllElements();

    // use the first subclass when there is no type selector
    if (first == null)
        first = parseSubclass();

    if (first == null)
        throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());

    return parseRemainingSubclasses(first);
}

private Evaluator parseRemainingSubclasses(Evaluator first) {
    Evaluator next = parseSubclass();
    if (next == null)
        return first;

    ArrayList<Evaluator> evaluators = new ArrayList<>(4);
    evaluators.add(first);
    do {
        evaluators.add(next);
    } while ((next = parseSubclass()) != null);
    return new CombiningEvaluator.And(evaluators);
}

private boolean isPseudoSelector() {
    return tq.matchChomp(':') || tq.matchChomp("::");
}

private Evaluator parseSubclass() {
    if (isPseudoSelector()) return parsePseudoSelector();
    else if (tq.matchChomp('#')) return byId();
    else if (tq.matchChomp('.')) return byClass();
    else if (tq.matches('[')) return byAttribute();
    else return null;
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
        default:
            throw new Selector.SelectorParseException("Could not parse query '%s': unknown pseudo '%s'", query, pseudo);
    }
}

private boolean isNodeSelector() {
    return tq.matchChomp("::");
}

private Evaluator parseNodeSelector() {
    if (isNodeSelector()) {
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
    } else {
        return parseSimpleSequence();
    }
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

private Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean prefix = cq.matchChomp('^');
    if (prefix && cq.isEmpty()) return new Evaluator.AttributeStarting("");
    String key = consumeAttributeName(cq, cq.matchChomp('*') ? "*" : cq.consumeCssIdentifier());
    cq.consumeWhitespace();
    if (cq.isEmpty()) return prefix ? new Evaluator.AttributeStarting(key) : key.equals("*") ?
        new Evaluator.AttributeStarting("") : new Evaluator.Attribute(key);
    Validate.isFalse(prefix || key.equals("*"), "Attribute value comparison requires an attribute name");
    AttributeOperator operator = null;
    for (AttributeOperator candidate : AttributeOperators) {
        if (cq.matchChomp(candidate.symbol)) { operator = candidate; break; }
    }
    Validate.notNull(operator, "Attribute operator expected");
    AttributeValue operand = consumeAttributeValue(cq, extendedValues);
    String value = operand.value;
    CaseSensitivity flag = operand.flag;
    switch (operator) {
        case Equals: return new Evaluator.AttributeWithValue(key, value, flag);
        case NotEquals: return new Evaluator.AttributeWithValueNot(key, value, flag);
        case StartsWith: return new Evaluator.AttributeWithValueStarting(key, value, flag);
        case EndsWith: return new Evaluator.AttributeWithValueEnding(key, value, flag);
        case Contains: return new Evaluator.AttributeWithValueContaining(key, value, flag);
        case ContainsToken: return new Evaluator.AttributeWithValueContainingToken(key, value, flag);
        case DashMatch: return new Evaluator.AttributeWithValueDashPrefix(key, value, flag);