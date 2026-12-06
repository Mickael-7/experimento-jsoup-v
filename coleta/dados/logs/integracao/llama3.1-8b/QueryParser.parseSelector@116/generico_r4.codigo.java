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

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        if (leadingCombinator != 0) out.append(leadingCombinator).append(' ');
        out.append(compounds.get(0));
        for (int i = 0; i < combinators.size(); i++) {
            char relation = combinators.get(i);
            out.append(' ');
            if (relation != ' ') out.append(relation).append(' ');
            out.append(compounds.get(i + 1));
        }
        return out.toString();
    }
}

// new method to build the evaluator
private Evaluator buildEvaluator(List<Evaluator> compounds, List<Character> combinators, char leading) {
    return new ComplexSelector(compounds, combinators, leading).evaluator();
}

// new method to build the relative evaluator
private Evaluator buildRelativeEvaluator(List<Evaluator> compounds, List<Character> combinators, char leading) {
    return new ComplexSelector(compounds, combinators, leading).relativeEvaluator();
}

// new method to parse the selector group
private List<ComplexSelector> parseSelectorGroup() {
    List<ComplexSelector> selectors = new ArrayList<>();
    do {
        selectors.add(parseSelector());
    } while (tq.matchChomp(','));
    return selectors;
}

// new method to parse the selector
private ComplexSelector parseSelector() {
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
    return buildEvaluator(compounds, combinators, leading);
}