private Evaluator parseSelector() {
    // ...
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
    // ...
}

private Evaluator parseSimpleSequence() {
    // SimpleSequence ::= TypeSelector? ( Hash | Class | Attribute | Pseudo )*
    // ...
}

private ComplexSelector parseSelectorGroup() {
    List<ComplexSelector> selectors = new ArrayList<>();
    do {
        selectors.add(parseSelector());
    } while (tq.matchChomp(','));
    return new SelectorGroup(selectors);
}

// ...

private static Evaluator combinator(Evaluator left, char combinator, Evaluator right) {
    // ...
}

private Evaluator parseSubclass() {
    //  Subclass: ID | Class | Attribute | Pseudo
    // ...
}

private Evaluator parsePseudoSelector() {
    // ...
}

private Evaluator parseNodeSelector() {
    // ...
}

private Evaluator byId() {
    // ...
}

private Evaluator byClass() {
    // ...
}

private Evaluator byTag() {
    // ...
}

private Evaluator byAttribute() {
    // ...
}

private Evaluator matchesAttr() {
    // ...
}

private Evaluator cssNthChild(boolean last, boolean ofType) {
    // ...
}

private Evaluator has() {
    // ...
}

private Evaluator is() {
    // ...
}

private Evaluator contains(boolean own) {
    // ...
}

private Evaluator containsWholeText(boolean own) {
    // ...
}

private Evaluator containsData() {
    // ...
}

private Evaluator matches(boolean own) {
    // ...
}

private Evaluator matchesWholeText(boolean own) {
    // ...
}

private Evaluator not() {
    // ...
}

public Evaluator parseSelector() {
    Validate.notEmpty(tq);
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
    return new ComplexSelector(compounds, combinators, leading).evaluator();
}

private Evaluator parseSimpleSequence() {
    Validate.notEmpty(tq);
    tq.consumeWhitespace();
    Evaluator first = null;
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

private Evaluator parseSubclass() {
    Validate.notEmpty(tq);
    if (tq.matchChomp('#')) return byId();
    else if (tq.matchChomp('.')) return byClass();
    else if (tq.matches('[')) return byAttribute();
    else if (tq.matchChomp("::")) return parseNodeSelector(); // ::comment etc
    else if (tq.matchChomp(':')) return parsePseudoSelector();
    else return null;
}

private Evaluator parsePseudoSelector() {
    final String pseudo = tq.consumeCssIdentifier();
    switch (pseudo) {
        // ...
    }
}

private Evaluator parseNodeSelector() {
    consumeStructuralStep();
    final String pseudo = tq.consumeCssIdentifier();
    Evaluator nodeType;
    switch (pseudo) {
        // ...
    }
    // ...
}

private Evaluator byId() {
    // ...
}

private Evaluator byClass() {
    // ...
}

private Evaluator byTag() {
    // ...
}

private Evaluator byAttribute() {
    // ...
}

private Evaluator matchesAttr() {
    // ...
}

private Evaluator cssNthChild(boolean last, boolean ofType) {
    // ...
}

private Evaluator has() {
    // ...
}

private Evaluator is() {
    // ...
}

private Evaluator contains(boolean own) {
    // ...
}

private Evaluator containsWholeText(boolean own) {
    // ...
}

private Evaluator containsData() {
    // ...
}

private Evaluator matches(boolean own) {
    // ...
}

private Evaluator matchesWholeText(boolean own) {
    // ...
}

private Evaluator not() {
    // ...
}

private void consumeStructuralStep() {
    Validate.isTrue(++complexity <= MaxQueryComplexity, "Query complexity exceeds maximum of " + MaxQueryComplexity);
}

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
}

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
        // ...
    }
}