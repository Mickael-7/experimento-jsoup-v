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

private ComplexSelector parseComplexSelector() {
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
    return new ComplexSelector(compounds, combinators);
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

private ComplexSelector parseCombinatorSelector() {
    char combinator = tq.consumeWhitespace() ? ' ' : 0;
    if (tq.matchesAny(Combinators)) combinator = tq.consume();
    else if (tq.matchesAny(SequenceEnders) || tq.isEmpty()) return new ComplexSelector(Collections.emptyList(), Collections.emptyList());

    ComplexSelector selector = parseComplexSelector();
    List<Character> combinators = new ArrayList<>();
    if (combinator != 0) {
        consumeStructuralStep();
        combinators.add(combinator);
        selector = new ComplexSelector(selector.compounds, new ArrayList<>(combinators));
    }
    return selector;
}

private Evaluator parseSelectorGroup() {
    List<ComplexSelector> selectors = new ArrayList<>();
    do {
        ComplexSelector selector = parseCombinatorSelector();
        if (selector.combinators.isEmpty()) {
            selectors.add(selector);
        } else {
            selectors.add(selector);
            if (selector.combinators.size() > 0) {
                throw new Selector.SelectorParseException("Combinator selector must be the first in a group");
            }
        }
    } while (tq.matchChomp(','));
    return new SelectorGroup(selectors);
}

private class ComplexSelector {
    final List<Evaluator> compounds;
    final List<Character> combinators;

    ComplexSelector(List<Evaluator> compounds, List<Character> combinators) {
        this.compounds = compounds;
        this.combinators = combinators;
    }

    Evaluator evaluator() {
        return evaluator(null);
    }

    Evaluator evaluator(@Nullable Evaluator anchor) {
        Evaluator left = compounds.get(0);
        if (anchor != null) left = combinator(anchor, left);
        for (int i = 1; i < compounds.size(); i++)
            left = combinator(left, compounds.get(i));
        return left;
    }

    private Evaluator combinator(Evaluator left, Evaluator right) {
        return new CombiningEvaluator.And(new StructuralEvaluator.RelativeAnchor(left), right);
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        for (Evaluator compound : compounds) {
            out.append(compound);
            if (combinators.contains(compound.getCombinator())) {
                out.append(' ');
                out.append(compound.getCombinator());
                out.append(' ');
            }
        }
        return out.toString();
    }
}

private SelectorGroup parseSelectorGroup() {
    List<ComplexSelector> selectors = new ArrayList<>();
    do {
        selectors.add(parseCombinatorSelector());
    } while (tq.matchChomp(','));
    return new SelectorGroup(selectors);
}

private Evaluator parseSelector() {
    return parseCombinatorSelector().evaluator();
}

private ComplexSelector parseCombinatorSelector() {
    char combinator = tq.consumeWhitespace() ? ' ' : 0;
    if (tq.matchesAny(Combinators)) combinator = tq.consume();
    else if (tq.matchesAny(SequenceEnders) || tq.isEmpty()) return new ComplexSelector(Collections.emptyList(), Collections.emptyList());

    ComplexSelector selector = parseComplexSelector();
    List<Character> combinators = new ArrayList<>();
    if (combinator != 0) {
        consumeStructuralStep();
        combinators.add(combinator);
        selector = new ComplexSelector(selector.compounds, new ArrayList<>(combinators));
    }
    return selector;
}

private Evaluator parseCombinatorSelector() {
    char combinator = tq.consumeWhitespace() ? ' ' : 0;
    if (tq.matchesAny(Combinators)) combinator = tq.consume();
    else if (tq.matchesAny(SequenceEnders) || tq.isEmpty()) return new Evaluator.AllElements();

    ComplexSelector selector = parseComplexSelector();
    List<Character> combinators = new ArrayList<>();
    if (combinator != 0) {
        consumeStructuralStep();
        combinators.add(combinator);
        selector = new ComplexSelector(selector.compounds, new ArrayList<>(combinators));
    }
    return selector.evaluator();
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