    private Evaluator parseSelector() {
        tq.consumeWhitespace();
        char leading = tq.matchesAny(Combinators) ? tq.consume() : 0;
        if (leading != 0) {
            consumeStructuralStep();
            return parseSelectorWithCombinator(leading);
        }
        return parseSimpleSequence();
    }

    private Evaluator parseSelectorWithCombinator(char leading) {
        List<Evaluator> compounds = new ArrayList<>();
        List<Character> combinators = new ArrayList<>();
        compounds.add(parseSimpleSequence());

        while (true) {
            char combinator = tq.consumeWhitespace() ? ' ' : 0;
            if (tq.matchesAny(Combinators)) {
                combinator = tq.consume();
            } else if (tq.matchesAny(SequenceEnders) || tq.isEmpty()) {
                break;
            }
            if (combinator == 0) {
                break;
            }
            consumeStructuralStep();
            combinators.add(combinator);
            compounds.add(parseSimpleSequence());
        }

        return new ComplexSelector(compounds, combinators, leading).evaluator();
    }

    private Evaluator parseSimpleSequence() {
        Evaluator first = null;
        tq.consumeWhitespace();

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

        List<Evaluator> evaluators = new ArrayList<>(4);
        evaluators.add(first);
        do {
            evaluators.add(next);
        } while ((next = parseSubclass()) != null);

        return new CombiningEvaluator.And(evaluators);
    }

    @Nullable
    private Evaluator parseSubclass() {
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