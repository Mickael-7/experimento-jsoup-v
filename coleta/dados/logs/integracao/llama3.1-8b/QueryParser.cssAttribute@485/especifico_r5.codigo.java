private Evaluator parseSelector() {
    tq.consumeWhitespace();
    char leading = tq.matchesAny(Combinators) ? tq.consume() : 0;
    if (leading != 0) consumeStructuralStep();
    Evaluator compound = parseSimpleSequence();
    List<Evaluator> compounds = Collections.singletonList(compound);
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
        first = new Evaluator.AllElements();

    // use the first subclass when there is no type selector
    if (first == null)
        first = parseSubclass();

    if (first == null)
        throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());

    Evaluator remaining = parseRemainingSubclasses(first);
    return new CombiningEvaluator.Or(compounds(first, remaining));
}

private Evaluator compounds(Evaluator first, Evaluator remaining) {
    if (first instanceof CombiningEvaluator.Or) {
        CombiningEvaluator.Or or = (CombiningEvaluator.Or) first;
        or.evaluators.add(remaining);
        return or;
    } else {
        return new CombiningEvaluator.Or(Collections.singletonList(first), Collections.singletonList(remaining));
    }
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

private Evaluator parseSubclass() {
    //  Subclass: ID | Class | Attribute | Pseudo
    if      (tq.matchChomp('#'))    return byId();
    else if (tq.matchChomp('.'))    return byClass();
    else if (tq.matches('['))       return byAttribute();
    else if (tq.matchChomp("::"))   return parseNodeSelector(); // ::comment etc
    else if (tq.matchChomp(':'))    return parsePseudoSelector();
    else                            return null;
}

private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
    switch (pseudo) {
        // ... (rest of the code remains the same)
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

private static Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
    // ... (rest of the code remains the same)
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

if (tq.matchesAny(Combinators)) {
    char combinator = tq.consume();
    // ...
} else if (tq.matchesAny(SequenceEnders) || tq.isEmpty()) {
    // ...
} else {
    // ...
}

if (tq.matchesAny(Combinators)) {
    char combinator = tq.consume();
    // ...
} else if (tq.matchesAny(SequenceEnders)) {
    // ...
} else if (tq.isEmpty()) {
    // ...
} else {
    // ...
}