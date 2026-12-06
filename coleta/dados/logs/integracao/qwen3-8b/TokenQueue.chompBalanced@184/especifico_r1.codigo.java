package org.jsoup.parser;

import org.jsoup.internal.StringUtil;
import org.jsoup.helper.Validate;

public class TokenQueue implements AutoCloseable {
    private static final char Esc = '\\'; // escape char for chomp balanced.
    private static final char Hyphen_Minus = '-';
    private static final char Unicode_Null = '\u0000';
    private static final char Replacement = '\uFFFD';

    private final CharacterReader reader;

    public TokenQueue(String data) {
        reader = new CharacterReader(data);
    }

    public boolean isEmpty() {
        return reader.isEmpty();
    }

    public int pos() {
        return reader.pos();
    }

    public char consume() {
        return reader.consume();
    }

    public void advance() {
        if (!isEmpty()) reader.advance();
    }

    char current() {
        return reader.current();
    }

    public boolean matches(String seq) {
        return reader.matchesIgnoreCase(seq);
    }

    public boolean matches(char c) {
        return reader.matches(c);
    }

    public boolean matchesAny(char... seq) {
        return reader.matchesAny(seq);
    }

    public boolean matchChomp(String seq) {
        return reader.matchConsumeIgnoreCase(seq);
    }

    public boolean matchChomp(char c) {
        if (reader.matches(c)) {
            consume();
            return true;
        }
        return false;
    }

    public boolean matchesWhitespace() {
        return StringUtil.isWhitespace(reader.current());
    }

    public boolean matchesWord() {
        return Character.isLetterOrDigit(reader.current());
    }

    public void consume(String seq) {
        boolean found = reader.matchConsumeIgnoreCase(seq);
        if (!found) throw new IllegalStateException("Queue did not match expected sequence");
    }

    public String consumeTo(String seq) {
        return reader.consumeTo(seq);
    }

    public String consumeToAny(String... seq) {
        StringBuilder sb = StringUtil.borrowBuilder();
        OUT: while (!isEmpty()) {
            for (String s : seq) {
                if (reader.matchesIgnoreCase(s)) break OUT;
            }
            sb.append(consume());
        }
        return StringUtil.releaseBuilder(sb);
    }

    public String chompBalanced(char open, char close) {
        return chompBalanced(open, close, 0);
    }

    public String chompBalancedRemainder(char open, char close) {
        return chompBalanced(open, close, 1);
    }

    private String chompBalanced(char open, char close, int depth) {
        StringBuilder accum = StringUtil.borrowBuilder();
        char prev = 0;
        boolean inSingle = false;
        boolean inDouble = false;
        boolean inRegexQE = false;
        reader.mark();

        processCharacters:
        while (depth > 0) {
            if (isEmpty()) break processCharacters;
            char c = consume();

            if (prev == Esc) {
                if (c == 'Q') inRegexQE = true;
                else if (c == 'E') inRegexQE = false;
                accum.append(c);
            } else {
                if (c == '\'' && c != open && !inDouble) inSingle = !inSingle;
                else if (c == '"' && c != open && !inSingle) inDouble = !inDouble;

                if (inSingle || inDouble || inRegexQE) {
                    accum.append(c);
                } else if (c == open) {
                    depth++;
                    if (depth > 1) accum.append(c);
                } else if (c == close) {
                    depth--;
                    if (depth > 0) accum.append(c);
                } else {
                    accum.append(c);
                }
            }
            prev = c;
        }

        String out = StringUtil.releaseBuilder(accum);
        if (depth > 0) {
            reader.rewindToMark();
            Validate.fail("Did not find balanced marker at '" + out + "'");
        }
        return out;
    }

    public static String unescape(String in) {
        if (in.indexOf(Esc) == -1) return in;

        StringBuilder out = StringUtil.borrowBuilder();
        char last = 0;
        for (char c : in.toCharArray()) {
            if (c == Esc) {
                if (last == Esc) {
                    out.append(c);
                    c = 0;
                }
            } else {
                out.append(c);
            }
            last = c;
        }
        return StringUtil.releaseBuilder(out);
    }

    public static String escapeCssIdentifier(String in) {
        if (in.isEmpty()) return in;

        StringBuilder out = StringUtil.borrowBuilder();
        TokenQueue q = new TokenQueue(in);

        char firstChar = q.current();
        if (firstChar == Hyphen_Minus) {
            q.advance();
            if (q.isEmpty()) {
                appendEscaped(out, Hyphen_Minus);
            } else {
                out.append(Hyphen_Minus);
                char secondChar = q.current();
                if (StringUtil.isDigit(secondChar)) {
                    appendEscapedCodepoint(out, q.consume());
                }
            }
        } else if (StringUtil.isDigit(firstChar)) {
            appendEscapedCodepoint(out, q.consume());
        }

        while (!q.isEmpty()) {
            char c = q.consume();
            if (c == Unicode_Null) {
                out.append(Replacement);
            } else if (c <= '\u001F' || c == '\u007F') {
                appendEscapedCodepoint(out, c);
            } else if (isIdent(c)) {
                out.append(c);
            } else {
                appendEscaped(out, c);
            }
        }

        q.close();
        return StringUtil.releaseBuilder(out);
    }

    private static void appendEscaped(StringBuilder out, char c) {
        out.append(Esc).append(c);
    }

    private static void appendEscapedCodepoint(StringBuilder out, char c) {
        out.append(Esc).append(Integer.toHexString(c)).append(' ');
    }

    public boolean consumeWhitespace() {
        boolean seen = false;
        while (matchesWhitespace()) {
            advance();
            seen = true;
        }
        return seen;
    }

    public String consumeElementSelector() {
        return consumeEscapedCssIdentifier(ElementSelectorChars);
    }

    private static final char[] ElementSelectorChars = {'*', '|', '_', '-'};

    public String consumeCssIdentifier() {
        if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");

        String identifier = reader.consumeMatching(TokenQueue::isIdent);
        char c = current();
        if (c != Esc && c != Unicode_Null) {
            return identifier;
        }

        StringBuilder out = StringUtil.borrowBuilder();
        if (!identifier.isEmpty()) {
            out.append(identifier);
        }

        while (!isEmpty()) {
            c = current();
            if (isIdent(c)) {
                out.append(consume());
            } else if (c == Unicode_Null) {
                advance();
                out.append(Replacement);
            } else if (c == Esc) {
                reader.mark();
                advance();
                if (!isEmpty() && isNewline(current())) {
                    reader.rewindToMark();
                    break;
                } else {
                    reader.unmark();
                    consumeCssEscapeSequenceInto(out);
                }
            } else {
                break;
            }
        }
        return StringUtil.releaseBuilder(out);
    }

    public String consumeCssValue() {
        if (matches('\'') || matches('"')) return consumeCssString();
        char first = current();
        Validate.isTrue(first == Unicode_Null || first == '\\' || first == '-' || first == '_' || Character.isLetter(first) || first >= 0x80,
            "Attribute value must be a CSS identifier or quoted string");
        if (first == '-') {
            reader.mark();
            advance();
            char next = current();
            boolean valid = !isEmpty() && (next == Unicode_Null || next == '-' || next == '_' || next == Esc || Character.isLetter(next) || next >= 0x80);
            reader.rewindToMark();
            Validate.isTrue(valid, "Attribute value must be a CSS identifier or quoted string");
        }
        String value = consumeCssIdentifier();
        Validate.notEmpty(value, "Attribute value expected");
        return value;
    }

    public String consumeCssValue(boolean extended) {
        if (!extended) return consumeCssValue();
        StringBuilder out = new StringBuilder();
        while (!isEmpty() && !matchesWhitespace()) {
            char c = consume();
            if (c == Esc) {
                Validate.isFalse(!isEmpty() && isNewline(current()), "Invalid escape in unquoted attribute value");
                consumeCssEscapeSequenceInto(out);
            } else {
                out.append(c == Unicode_Null ? Replacement : c);
            }
        }
        Validate.isTrue(out.length() != 0, "Attribute value expected");
        return out.toString();
    }

    private String consumeCssString() {
        char quote = consume();
        Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");
        StringBuilder out = new StringBuilder();
        while (!isEmpty()) {
            char c = consume();
            if (c == quote) return out.toString();
            if (c == '\\') {
                if (isEmpty()) break;
                if (isNewline(current())) {
                    char newline = consume();
                    if (newline == '\r' && current() == '\n') advance();
                } else consumeCssEscapeSequenceInto(out);
            } else {
                Validate.isFalse(isNewline(c), "Unescaped newline in CSS string");
                out.append(c == Unicode_Null ? Replacement : c);
            }
        }
        throw new IllegalArgumentException("Unclosed CSS string");
    }

    private void consumeCssEscapeSequenceInto(StringBuilder out) {
        if (isEmpty()) {
            out.append(Replacement);
            return;
        }

        char firstEscaped = consume();
        if