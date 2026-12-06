private Evaluator parseSelector() {
    if (!tq.isEmpty()) {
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
    } else {
        return parseSimpleSequence();
    }
}

private Evaluator parseSimpleSequence() {
    if (!tq.isEmpty()) {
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
    } else {
        return null;
    }
}

private Evaluator parseRemainingSubclasses(Evaluator first) {
    if (!tq.isEmpty()) {
        Evaluator next = parseSubclass();
        if (next == null)
            return first;

        ArrayList<Evaluator> evaluators = new ArrayList<>(4);
        evaluators.add(first);
        do {
            evaluators.add(next);
        } while ((next = parseSubclass()) != null);
        return new CombiningEvaluator.And(evaluators);
    } else {
        return first;
    }
}

private ComplexSelector parseSelector() {
    return new ComplexSelector(parseSimpleSequence(), new ArrayList<>(), 0);
}

private Evaluator parseSelectorGroup() {
    List<ComplexSelector> selectors = new ArrayList<>();
    do {
        selectors.add(parseSelector());
    } while (tq.matchChomp(','));
    return new SelectorGroup(selectors);
}

private Evaluator parseSelectorGroup() {
    if (!tq.isEmpty()) {
        List<ComplexSelector> selectors = new ArrayList<>();
        do {
            selectors.add(parseSelector());
        } while (tq.matchChomp(','));
        return new SelectorGroup(selectors);
    } else {
        return null;
    }
}

private Evaluator parseSimpleSequence() {
    if (!tq.isEmpty()) {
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

        return first;
    } else {
        return null;
    }
}

private Evaluator parseSubclass() {
    if (!tq.isEmpty()) {
        //  Subclass: ID | Class | Attribute | Pseudo
        if      (tq.matchChomp('#'))    return byId();
        else if (tq.matchChomp('.'))    return byClass();
        else if (tq.matches('['))       return byAttribute();
        else if (tq.matchChomp("::"))   return parseNodeSelector(); // ::comment etc
        else if (tq.matchChomp(':'))    return parsePseudoSelector();
        else                            return null;
    } else {
        return null;
    }
}

private Evaluator parsePseudoSelector() {
    if (!tq.isEmpty()) {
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
    } else {
        throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
    }
}

private Evaluator parseNodeSelector() {
    if (!tq.isEmpty()) {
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
        throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
    }
}

private Evaluator has() {
    if (!tq.isEmpty()) {
        String err = ":has() must have a selector";
        SelectorGroup group = parseNestedSelectorGroup(err);
        return new HasEvaluator(group.toString(), planTraversals(group));
    } else {
        throw new Selector.SelectorParseException(":has() must have a selector");
    }
}

private Evaluator is() {
    if (!tq.isEmpty()) {
        return parseNested(StructuralEvaluator.Is::new, ":is() must have a selector");
    } else {
        throw new Selector.SelectorParseException(":is() must have a selector");
    }
}

private Evaluator not() {
    if (!tq.isEmpty()) {
        return parseNested(StructuralEvaluator.Not::new, ":not(selector) subselect must not be empty");
    } else {
        throw new Selector.SelectorParseException(":not(selector) subselect must not be empty");
    }
}

private Evaluator contains(boolean own) {
    if (!tq.isEmpty()) {
        String query = own ? ":containsOwn" : ":contains";
        String searchText = TokenQueue.unescape(consumeParens());
        Validate.notEmpty(searchText,