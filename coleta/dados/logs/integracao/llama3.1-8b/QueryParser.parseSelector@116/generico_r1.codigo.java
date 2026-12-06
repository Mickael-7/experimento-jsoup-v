private ComplexSelector parseSelector() {
    consumeWhitespace();
    char leading = consumeCombinator();
    List<Evaluator> compounds = Collections.singletonList(parseSimpleSequence());
    List<Character> combinators = Collections.emptyList();
    do {
        char combinator = consumeWhitespace() ? ' ' : 0;
        if (combinator != 0) {
            consumeCombinator();
            if (combinators.isEmpty()) {
                compounds = new ArrayList<>(compounds);
                combinators = new ArrayList<>();
            }
            combinators.add(combinator);
            compounds.add(parseSimpleSequence());
        } else {
            break;
        }
    } while (true);
    return new ComplexSelector(compounds, combinators, leading);
}

private char consumeCombinator() {
    char combinator = tq.matchesAny(Combinators) ? tq.consume() : 0;
    if (combinator != 0) {
        consumeStructuralStep();
    }
    return combinator;
}

private Evaluator parseSimpleSequence() {
    // SimpleSequence ::= TypeSelector? ( Hash | Class | Attribute | Pseudo )*
    Evaluator first = null;
    consumeWhitespace();
    if (tq.matchesWord() || tq.matches("*|")) {
        first = byTag();
    } else if (tq.matchChomp('*')) {
        first = new Evaluator.AllElements();
    } else {
        first = parseSubclass();
    }
    if (first == null) {
        throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
    }
    return parseRemainingSubclasses(first);
}

private Evaluator parseRemainingSubclasses(Evaluator first) {
    Evaluator next = parseSubclass();
    if (next == null) {
        return first;
    }
    ArrayList<Evaluator> evaluators = new ArrayList<>(4);
    evaluators.add(first);
    do {
        evaluators.add(next);
    } while ((next = parseSubclass()) != null);
    return new CombiningEvaluator.And(evaluators);
}

private Evaluator parseSubclass() {
    // Subclass: ID | Class | Attribute | Pseudo
    if (tq.matchChomp('#')) {
        return byId();
    } else if (tq.matchChomp('.')) {
        return byClass();
    } else if (tq.matches('[')) {
        return byAttribute();
    } else if (tq.matchChomp("::")) {
        return parseNodeSelector();
    } else if (tq.matchChomp(':')) {
        return parsePseudoSelector();
    } else {
        return null;
    }
}

private char consumeCombinator() {
    char combinator = tq.matchesAny(Combinators) ? tq.consume() : 0;
    if (combinator != 0) {
        consumeStructuralStep();
    }
    return combinator;
}

private Evaluator parseRemainingSubclasses(Evaluator first) {
    Evaluator next = parseSubclass();
    if (next == null) {
        return first;
    }
    ArrayList<Evaluator> evaluators = new ArrayList<>(4);
    evaluators.add(first);
    do {
        evaluators.add(next);
    } while ((next = parseSubclass()) != null);
    return new CombiningEvaluator.And(evaluators);
}