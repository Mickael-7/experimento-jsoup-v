package org.jsoup.select;

import org.jsoup.helper.Regex;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.CDataNode;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.LeafNode;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.ProcessingInstruction;
import org.jsoup.nodes.TextNode;
import org.jsoup.parser.TokenQueue;
import org.jsoup.select.HasEvaluator.Traversal;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.StringUtil.trimAsciiWhitespace;
import static org.jsoup.select.StructuralEvaluator.ImmediateParentRun;

/**
 * Parses a CSS selector into an Evaluator tree.
 */
public class QueryParser implements AutoCloseable {
    private final static char[] Combinators = {'>', '+', '~'}; // ' ' is also a combinator, but found implicitly
    private static final AttributeOperator[] AttributeOperators = AttributeOperator.values();
    private final static char[] SequenceEnders = {',', ')'};
    static final int MaxQueryComplexity = 128;

    private final TokenQueue tq;
    private final String query;
    private final boolean web;
    private boolean inNodeContext; // ::comment:contains should act on node value, vs element text
    private int complexity;

    /**
     * Create a new QueryParser.
     * @param query CSS query
     */
    private QueryParser(String query, boolean web) {
        this.web = web;
        Validate.notEmpty(query);
        query = trimAsciiWhitespace(query);
        this.query = query;
        this.tq = new TokenQueue(query);
    }

    /**
     * Parse a CSS query into an Evaluator. If you are evaluating the same query repeatedly, it may be more efficient to
     * parse it once and reuse the Evaluator.

     * <p>A query may contain at most {@value #MaxQueryComplexity} combinators, node selectors, and {@code :has()},
     * {@code :is()}, or {@code :not()} expressions in total, across all selector alternatives.</p>

     * @param query CSS query
     * @return Evaluator
     * @see Selector selector query syntax
     * @throws Selector.SelectorParseException if the CSS query is invalid or exceeds the complexity limit
     */
    public static Evaluator parse(String query) {
        return parse(query, QueryMode.current() == QueryMode.Web);
    }

    static Evaluator parse(String query, boolean web) {
        return Evaluator.withMode(web, () -> {
            try (QueryParser p = new QueryParser(query, web)) {
                return p.parse();
            } catch (IllegalArgumentException e) {
                throw new Selector.SelectorParseException(e.getMessage());
            }
        });
    }

    /**
     * Parse the query. We use this simplified expression of the grammar:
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

     * See <a href="https://www.w3.org/TR/selectors-4/#grammar">selectors-4</a> for the real thing
     */
    Evaluator parse() {
        Evaluator eval = parseSelectorGroup().evaluator();
        tq.consumeWhitespace();
        if (!tq.isEmpty())
            throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());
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
            if (selectors.size() == 1)
                return first;

            ArrayList<Evaluator> evaluators = new ArrayList<>(selectors.size());
            // preserve a leading Or's flat evaluation order, e.g. the two alternatives compiled for *|tag
            if (first instanceof CombiningEvaluator.Or)
                evaluators.addAll(((CombiningEvaluator.Or) first).evaluators);
            else
                evaluators.add(first);
            for (int i = 1; i < selectors.size(); i++)
                evaluators.add(selectors.get(i).evaluator());
            return new CombiningEvaluator.Or(evaluators);
        }

        @Override
        public String toString() {
            return StringUtil.join(selectors, ", ");
        }
    }

    Evaluator parseSimpleSequence() {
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
            throw new Selector.SelectorParseException("Could not parse query '%s': unexpected token at '%s'", query, tq.remainder());

        return parseRemainingSubclasses(first);
    }

    /** Parses and combines any subclasses that follow the first evaluator. */
    private Evaluator parseRemainingSubclasses(Evaluator first) {
        Evaluator next = parseSubclass();
        if (next == null)
            return first;

        ArrayList<Evaluator> evaluators = new ArrayList<>(4);
        evaluators.add(first);
        do {
            evaluators.add(next);
        } while ((next = parseSubclass()) != null