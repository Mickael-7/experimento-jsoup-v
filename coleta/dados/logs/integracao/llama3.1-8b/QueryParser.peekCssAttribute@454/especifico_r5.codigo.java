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
        default -> throw new Selector.SelectorParseException("Could not parse query '%s': unknown node type '::%s'", query, pseudo);
    };
}

private Evaluator parseNodeSelector() {
    consumeStructuralStep();
    final String pseudo = tq.consumeCssIdentifier();
    Evaluator nodeType;
    switch (pseudo) {
        case "node" -> nodeType = new NodeEvaluator.InstanceType(Node.class, pseudo);
        case "leafnode" -> nodeType = new NodeEvaluator.InstanceType(LeafNode.class, pseudo);
        case "text" -> nodeType = new NodeEvaluator.InstanceType(TextNode.class, pseudo);
        case "comment" -> nodeType = new NodeEvaluator.InstanceType(Comment.class, pseudo);
        case "data" -> nodeType = new NodeEvaluator.InstanceType(DataNode.class, pseudo);
        case "cdata" -> nodeType = new NodeEvaluator.InstanceType(CDataNode.class, pseudo);
        case "pi" -> nodeType = piSelector();
        default -> throw new Selector.SelectorParseException(
            "Could not parse query '%s': unknown node type '::%s'", query, pseudo);
    }

    boolean previousNodeContext = inNodeContext;
    inNodeContext = true;
    try {
        return parseRemainingSubclasses(nodeType);
    } finally {
        inNodeContext = previousNodeContext;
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

private static Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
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
    return switch (operator) {
        case Equals -> new Evaluator.AttributeWithValue(key, value, flag);
        case NotEquals -> new Evaluator.AttributeWithValueNot(key, value, flag);
        case StartsWith -> new Evaluator.AttributeWithValueStarting(key, value, flag);
        case EndsWith -> new Evaluator.AttributeWithValueEnding(key, value, flag);
        case Contains -> new Evaluator.AttributeWithValueContaining(key, value, flag);
        case ContainsToken -> new Evaluator.AttributeWithValueContainingToken(key, value, flag);
        case DashMatch -> new Evaluator.AttributeWithValueDashPrefix(key, value, flag);
        default -> throw new IllegalArgumentException("Unknown attribute operator: " + operator);
    };
}

private static AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean quoted = cq.matches('\'') || cq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extendedValues && !quoted) {
        StringBuilder out = new StringBuilder();
        String whitespace = "";
        while (!cq.isEmpty()) {
            String part = cq.consumeCssValue(true);
            StringBuilder nextWhitespace = new StringBuilder();
            while (cq.matchesWhitespace()) nextWhitespace.append(cq.consume());
            CaseSensitivity nextFlag = attributeCase(part);
            if (cq.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default)
                flag = nextFlag;
            else
                out.append(whitespace).append(part);
            whitespace = nextWhitespace.toString();
        }
        value = out.toString();
    } else {
        Validate.isFalse(cq.isEmpty(), "Attribute value expected");
        value = cq.consumeCssValue();
        boolean separated = cq.consumeWhitespace();
        if (!cq.isEmpty()) {
            Validate.isTrue(quoted || separated, "Attribute flag must follow a quoted value or whitespace");
            String name = cq.consumeCssIdentifier();
            flag = attributeCase(name);
            Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
            cq.consumeWhitespace();
        }
    }
    Validate.isTrue(cq.isEmpty(), "Unexpected token after attribute value");
    return new AttributeValue(value, flag);
}

private static CaseSensitivity attributeCase(String value) {
    String name = asciiLowerCase(value);
    return name.equals("i") ? CaseSensitivity.Insensitive :
        name.equals("s") ? CaseSensitivity.Sensitive : CaseSensitivity.Default;
}

private static String consumeAttributeName(TokenQueue cq, String key) {
    Validate.notEmpty(key, "Attribute name expected");
    if (cq.matchChomp(':')) {
        String local = cq.consumeCssIdentifier();
        Validate.isFalse(key.equals("abs") && local.isEmpty(), "Absolute attribute key must have a name");
        Validate.notEmpty(local, "Attribute name expected");
        key += ":" + local;
    }
    return key;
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
            traversals.add(new Traversal(alternatives, startsAtSibling, descend, next