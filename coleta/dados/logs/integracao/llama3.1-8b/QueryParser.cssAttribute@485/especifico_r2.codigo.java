private Evaluator parseSelector() {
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

// ...

private class ComplexSelector {
    final List<Evaluator> compounds;
    final List<Character> combinators;
    final char leadingCombinator;

    ComplexSelector(List<Evaluator> compounds, List<Character> combinators, char leading) {
        this.compounds = compounds;
        this.combinators = combinators;
        leadingCombinator = leading;
    }

    Evaluator evaluator() {
        return evaluator(leadingCombinator != 0 ? new StructuralEvaluator.QueryRoot() : null);
    }

    Evaluator relativeEvaluator() {
        if (compounds.size() == 1 && (leadingCombinator != '+' || !wantsNodes()))
            return compounds.get(0); // traversal already guarantees the leading relationship
        return evaluator(leadingCombinator != 0 || web ? new StructuralEvaluator.RelativeAnchor() : null);
    }

    private Evaluator evaluator(@Nullable Evaluator anchor) {
        return combineCompounds(compounds, anchor);
    }

    private Evaluator combineCompounds(List<Evaluator> compounds, @Nullable Evaluator anchor) {
        if (anchor != null) {
            Evaluator left = anchor;
            for (int i = 0; i < compounds.size(); i++) {
                left = combinator(left, combinators.get(i), compounds.get(i));
            }
            return left;
        } else {
            if (compounds.size() == 1) {
                return compounds.get(0);
            } else {
                return new CombiningEvaluator.And(compounds);
            }
        }
    }

    // ...

    private Evaluator combinator(Evaluator left, char combinator, Evaluator right) {
        if (combinator == ' ') {
            return new CombiningEvaluator.And(new StructuralEvaluator.Ancestor(left), right);
        } else {
            return new CombiningEvaluator.And(new StructuralEvaluator.Relationship(combinator, left), right);
        }
    }
}

// ...

private class CombiningEvaluator {
    // ...

    public static Evaluator And(List<Evaluator> evaluators) {
        return new And(evaluators);
    }

    public static Evaluator Or(List<Evaluator> evaluators) {
        return new Or(evaluators);
    }
}

// ...

private class StructuralEvaluator {
    // ...

    public static class Relationship {
        final char relationship;
        final Evaluator evaluator;

        Relationship(char relationship, Evaluator evaluator) {
            this.relationship = relationship;
            this.evaluator = evaluator;
        }

        @Override
        public String toString() {
            return "StructuralEvaluator.Relationship{" +
                    "relationship=" + relationship +
                    ", evaluator=" + evaluator +
                    '}';
        }
    }

    // ...
}

private Evaluator parseSelectorGroup() {
    List<ComplexSelector> selectors = new ArrayList<>();
    do {
        selectors.add(parseSelector());
    } while (tq.matchChomp(','));
    return new SelectorGroup(selectors);
}

// ...

private class SelectorGroup {
    final List<ComplexSelector> selectors;

    SelectorGroup(List<ComplexSelector> selectors) {
        this.selectors = selectors;
    }

    Evaluator evaluator() {
        Evaluator first = selectors.get(0).evaluator();
        if (selectors.size() == 1)
            return first;

        ArrayList<Evaluator> evaluators = new ArrayList<>(selectors.size());
        for (ComplexSelector selector : selectors) {
            evaluators.add(selector.evaluator());
        }
        return new CombiningEvaluator.Or(evaluators);
    }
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

    return parseRemainingSubclasses(first);
}

// ...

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

// ...

Evaluator parseSubclass() {
    //  Subclass: ID | Class | Attribute | Pseudo
    if      (tq.matchChomp('#'))    return byId();
    else if (tq.matchChomp('.'))    return byClass();
    else if (tq.matches('['))       return byAttribute();
    else if (tq.matchChomp("::"))   return parseNodeSelector(); // ::comment etc
    else if (tq.matchChomp(':'))    return parsePseudoSelector();
    else                            return null;
}

// ...

private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
    switch (pseudo) {
        // ...
        default:
            return parseNestedSelector(pseudo, "Could not parse query '%s': unknown pseudo selector '%s'", query, pseudo);
    }
}

private Evaluator parseNestedSelector(String pseudo, String err) {
    return parseNested((evaluator -> new StructuralEvaluator.PseudoSelector(evaluator, pseudo)), err);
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

    return first;
}

private Evaluator parseSimpleSequence() {
    // SimpleSequence ::= TypeSelector? ( Hash | Class | Pseudo )*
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
        throw new Selector