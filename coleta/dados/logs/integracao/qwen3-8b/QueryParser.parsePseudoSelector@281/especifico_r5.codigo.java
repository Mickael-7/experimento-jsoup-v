    private Evaluator parsePseudoSelector() {
        final String pseudo = tq.consumeCssIdentifier();
        return handlePseudoSelector(pseudo);
    }

    private Evaluator handlePseudoSelector(String pseudo) {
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

    private void consumeStructuralStep() {
        Validate.isTrue(++complexity <= MaxQueryComplexity, "Query complexity exceeds maximum of " + MaxQueryComplexity);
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

        boolean previousNodeContext = inNodeContext;
        inNodeContext = true;
        try {
            return parseRemainingSubclasses(nodeType);
        } finally {
            inNodeContext = previousNodeContext;
        }
    }

    private Evaluator piSelector() {
        if (!tq.matches('('))
            return new NodeEvaluator.InstanceType(ProcessingInstruction.class, "pi");

        String argument = trimAsciiWhitespace(consumeParens());
        Validate.notEmpty(argument, "::pi target must not be empty");
        try (TokenQueue targetQueue = new TokenQueue(argument)) {
            String target = targetQueue.consumeCssIdentifier();
            targetQueue.consumeWhitespace();
            Validate.isTrue(targetQueue.isEmpty(), "::pi target must be a CSS identifier");
            return new NodeEvaluator.ProcessingInstructionTarget(target);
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

    @Nullable Evaluator parseSubclass() {
        //  Subclass: ID | Class | Attribute | Pseudo
        if      (tq.matchChomp('#'))    return byId();
        else if (tq.matchChomp('.'))    return byClass();
        else if (tq.matches('['))       return byAttribute();
        else if (tq.matchChomp("::"))   return parseNodeSelector(); // ::comment etc
        else if (tq.matchChomp(':'))    return parsePseudoSelector();
        else                            return null;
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

    static String peekCssAttribute(String query, int offset, boolean extendedValues) {
        int start = offset + 1;
        char quote = 0;
        int depth = 1;
        for (int pos = start; pos < query.length(); pos++) {
            char c = query.charAt(pos);
            if (c == '\\') {
                pos++;
                continue;
            }
            if (quote != 0) {
                if (c == quote) quote = 0;
            } else if (c == '\'' || c == '"') {
                quote = c;
            } else if (extendedValues && c == '[') {
                depth++; // preserve unquoted values such as http://[::1]/
            } else if (c == ']' && --depth == 0) {
                return query.substring(start, pos);
            }
        }
        throw new Selector.SelectorParseException("Did not find balanced marker at '%s'", query.substring(start));
    }

    static void consumeAttribute(TokenQueue tq, String attribute) {
        for (int i = 0; i < attribute.length() + 2; i++) tq.advance();
    }

    static Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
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
            case EndsWith: return new Evaluator.AttributeWithValueEnding(key, value