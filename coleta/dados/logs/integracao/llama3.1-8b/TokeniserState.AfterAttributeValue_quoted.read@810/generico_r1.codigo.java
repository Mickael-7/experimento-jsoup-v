package org.jsoup.parser;

import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.DocumentType;

import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;

/**
 * States and transition activations for the Tokeniser.
 */
enum TokeniserState {
    // ... (rest of the enum)

    /**
     * Reads an XML doctype internal subset as opaque text so it can be re-emitted without parsing declarations.
     * Only used when in XML mode; HTML spec will drop these as Bogus.
     */
    DoctypeInternalSubset {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctypeInternalSubset(t, r, this);
        }
    };

    abstract void read(Tokeniser t, CharacterReader r);

    // ... (rest of the class)
}

/**
 * Reads an XML doctype internal subset as opaque text so it can be re-emitted without parsing declarations.
 * Only used when in XML mode; HTML spec will drop these as Bogus.
 *
 * @param t Tokeniser.
 * @param r CharacterReader.
 */
private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
    byte context = None;
    TokenData subset = t.doctypePending.internalSubset;

    while (true) {
        char c = r.consume();
        switch (c) {
            case '\'':
                subset.append(c);
                if (context == None) context = SingleQuote;
                else if (context == SingleQuote) context = None;
                break;
            case '"':
                subset.append(c);
                if (context == None) context = DoubleQuote;
                else if (context == DoubleQuote) context = None;
                break;
            case '<':
                subset.append(c);
                if (context == None) {
                    if (r.matchConsume("!--")) {
                        subset.append("!--");
                        context = Comment;
                    } else if (r.matchConsume("?")) {
                        subset.append('?');
                        context = ProcessingInstruction;
                    }
                }
                break;
            case '-':
                subset.append(c);
                if (context == Comment && r.matchConsume("->")) {
                    subset.append("->");
                    context = None;
                }
                break;
            case '?':
                subset.append(c);
                if (context == ProcessingInstruction && r.matches('>')) {
                    r.advance();
                    subset.append('>');
                    context = None;
                }
                break;
            case ']':
                if (context == None) {
                    String ws = r.consumeMatching(StringUtil::isWhitespace);
                    if (r.matches('>')) {
                        r.advance();
                        t.emitDoctypePending();
                        t.transition(Data);
                        return;
                    }
                    subset.append(c);
                    subset.append(ws);
                    break;
                }
                subset.append(c);
                break;
            case nullChar:
                t.error(current);
                subset.append(replacementChar);
                break;
            case eof:
                t.eofError(current);
                t.emitDoctypePending();
                t.transition(Data);
                return;
            default:
                subset.append(c);
                break;
        }
    }
}