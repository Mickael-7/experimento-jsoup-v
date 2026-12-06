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
    return createComplexSelector(compounds, combinators, leading);
}

private Evaluator createComplexSelector(List<Evaluator> compounds, List<Character> combinators, char leading) {
    return new ComplexSelector(compounds, combinators, leading);
}

private final class ComplexSelector {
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
        Evaluator left = compounds.get(0);
        if (anchor != null) left = combinator(anchor, leadingCombinator == 0 ? ' ' : leadingCombinator, left);
        for (int i = 0; i < combinators.size(); i++)
            left = combinator(left, combinators.get(i), compounds.get(i + 1));
        return left;
    }

    boolean wantsNodes() {
        for (Evaluator compound : compounds) if (compound.wantsNodes()) return true;
        return false;
    }

    Evaluator combinator(Evaluator left, char combinator, Evaluator right) {
        switch (combinator) {
            case '>':
                ImmediateParentRun run = left instanceof ImmediateParentRun ?
                    (ImmediateParentRun) left : new ImmediateParentRun(left);
                run.add(right);
                return run;
            case ' ':
                return new CombiningEvaluator.And(new StructuralEvaluator.Ancestor(left), right);
            case '+':
                return new CombiningEvaluator.And(new StructuralEvaluator.ImmediatePreviousSibling(left), right);
            case '~':
                return new CombiningEvaluator.And(new StructuralEvaluator.PreviousSibling(left), right);
            default:
                throw new Selector.SelectorParseException("Unknown combinator '%s'", combinator);
        }
    }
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
    else if (tq.matchCh