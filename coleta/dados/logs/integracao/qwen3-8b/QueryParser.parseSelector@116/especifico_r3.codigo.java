    /**
     * Parses the query. We use this simplified expression of the grammar:
     * <pre>
     * SelectorGroup   ::= Selector (',' Selector)*
     * Selector        ::= [ Combinator ] SimpleSequence ( Combinator SimpleSequence )*
     * SimpleSequence  ::= [ TypeSelector ] ( ID | Class | Attribute | Pseudo )*
     * Pseudo           ::= ':' Name [ '(' SelectorGroup ')' ]
     * Combinator      ::= S+         // descendant (whitespace)
     * | '>'       // child
     * | '+'       // adjacent sibling
     * | '~'       // general sibling
     * </pre>
     *
     * See <a href="https://www.w3.org/TR/selectors-4/#grammar">selectors-4</a> for the real thing
     */
    Evaluator parse() {
        Evaluator eval = parseSelectorGroup().evaluator();
        tq.consumeWhitespace();
        if (!tq.isEmpty()) {
            throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
        }
        return eval;
    }

    /** Parses an ordered group of comma-separated selectors. */
    private SelectorGroup parseSelectorGroup() {
        List<ComplexSelector> selectors = new ArrayList<>();
        do {
            selectors.add(parseSelector());
        } while (tq.matchChomp(','));
        return new SelectorGroup(selectors);
    }

    private ComplexSelector parseSelector() {
        tq.consumeWhitespace();
        char leading = tq.matchesAny(Combinators) ? tq.consume() : 0;
        if (leading != 0) {
            consumeStructuralStep();
        }
        List<Evaluator> compounds = Collections.singletonList(parseSimpleSequence());
        List<Character> combinators = Collections.emptyList();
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
            if (combinators.isEmpty()) {
                compounds = new ArrayList<>(compounds);
                combinators = new ArrayList<>();
            }
            combinators.add(combinator);
            compounds.add(parseSimpleSequence());
        }
        return new ComplexSelector(compounds, combinators, leading);
    }

    /** Stores selector parts and relationships, such as {@code div.product > a}, for ordinary queries and {@code :has()}. */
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
            if (compounds.size() == 1 && (leadingCombinator != '+' || !wantsNodes())) {
                return compounds.get(0);
            }
            return evaluator(leadingCombinator != 0 || web ? new StructuralEvaluator.RelativeAnchor() : null);
        }

        private Evaluator evaluator(@Nullable Evaluator anchor) {
            Evaluator left = compounds.get(0);
            if (anchor != null) {
                left = combinator(anchor, leadingCombinator == 0 ? ' ' : leadingCombinator, left);
            }
            for (int i = 0; i < combinators.size(); i++) {
                left = combinator(left, combinators.get(i), compounds.get(i + 1));
            }
            return left;
        }

        boolean wantsNodes() {
            for (Evaluator compound : compounds) {
                if (compound.wantsNodes()) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public String toString() {
            StringBuilder out = new StringBuilder();
            if (leadingCombinator != 0) {
                out.append(leadingCombinator).append(' ');
            }
            out.append(compounds.get(0));
            for (int i = 0; i < combinators.size(); i++) {
                char relation = combinators.get(i);
                out.append(' ');
                if (relation != ' ') {
                    out.append(relation).append(' ');
                }
                out.append(compounds.get(i + 1));
            }
            return out.toString();
        }
    }

    /** A parsed selector group that can be compiled or rendered in source order. */
    private static final class SelectorGroup {
        final List<ComplexSelector> selectors;

        /** Creates a group from its selectors in source order. */
        SelectorGroup(List<ComplexSelector> selectors) {
            this.selectors = selectors;
        }

        /** Build the selectors into a single evaluator. */
        Evaluator evaluator() {
            Evaluator first = selectors.get(0).evaluator();
            if (selectors.size() == 1) {
                return first;
            }

            ArrayList<Evaluator> evaluators = new ArrayList<>(selectors.size());
            // preserve a leading Or's flat evaluation order, e.g. the two alternatives compiled for *|tag
            if (first instanceof CombiningEvaluator.Or) {
                evaluators.addAll(((CombiningEvaluator.Or) first).evaluators);
            } else {
                evaluators.add(first);
            }
            for (int i = 1; i < selectors.size(); i++) {
                evaluators.add(selectors.get(i).evaluator());
            }
            return new CombiningEvaluator.Or(evaluators);
        }

        @Override
        public String toString() {
            return StringUtil.join(selectors, ", ");
        }
    }

    Evaluator parseSimpleSequence() {
        tq.consumeWhitespace();
        Evaluator first = null;

        // one optional type selector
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

    /** Parses and combines any subclasses that follow the first evaluator. */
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

    static Evaluator combinator(Evaluator left, char combinator, Evaluator right) {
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

    @Nullable
    Evaluator parseSubclass() {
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
            case