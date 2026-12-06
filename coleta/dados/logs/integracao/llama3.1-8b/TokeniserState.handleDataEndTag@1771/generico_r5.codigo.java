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
    // ... (rest of the enum remains the same)

    /**
     * Handles the common RCDATA, RAWTEXT, and script-data end tag name states.
     */
    private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.tagPending.appendTagName(name);
            return;
        }

        if (!r.isEmpty()) {
            char c = r.current();
            if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
                r.advance();
                t.tagPending.appendTagName(c);
                return;
            }
        }

        if (t.isAppropriateEndTagToken() && !r.isEmpty()) {
            switch (r.current()) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    r.advance();
                    t.transition(BeforeAttributeName);
                    return;
                case '/':
                    r.advance();
                    t.transition(SelfClosingStartTag);
                    return;
                case '>':
                    r.advance();
                    t.emitTagPending();
                    t.transition(Data);
                    return;
            }
        }

        t.emit("</");
        t.emit(t.tagPending.name());
        t.transition(elseTransition); // reconsume the current character in the text state
    }

    // ... (rest of the enum remains the same)

    private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        // ... (rest of the method remains the same)

    }

    // Extracted a method from the switch statement to make it easier to read
    private static boolean isCustomEndTagNameChar(char c) {
        return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
    }

    private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
        // ... (rest of the method remains the same)

    }

    private static void readCharRef(Tokeniser t, TokeniserState advance) {
        // ... (rest of the method remains the same)

    }

    private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
        // ... (rest of the method remains the same)

    }

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        // ... (rest of the method remains the same)

    }

    private static boolean isProcessingInstructionWhitespace(Tokeniser tokeniser, char c) {
        return c == '\t' || c == '\n' || c == '\r' || c == ' ' || tokeniser.syntax != xml && c == '\f';
    }

    private static boolean isHtmlProcessingInstructionTarget(char c) {
        return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' || c == '_';
    }

    // Extracted a method from the switch statement to make it easier to read
    private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        // ... (rest of the method remains the same)
    }
}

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
    // ... (rest of the enum remains the same)

    /**
     * Extracted a method to handle the common RCDATA, RAWTEXT, and script-data end tag name states.
     */
    public static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        // ... (rest of the method remains the same)
    }

    // ... (rest of the enum remains the same)
}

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
    // ... (rest of the enum remains the same)

    /**
     * Extracted a method to handle the common RCDATA, RAWTEXT, and script-data end tag name states.
     */
    public static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        // ... (rest of the method remains the same)
    }

    /**
     * Extracted a method to handle the internal subset of a doctype in XML mode.
     */
    public static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        // ... (rest of the method remains the same)
    }

    // ... (rest of the enum remains the same)
}

package org.jsoup.parser;

import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.DocumentType;

import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;

/**
 * States and transition activations for the Tokeniser.
 */
public class TokeniserState {
    // ... (rest of the class remains the same)

    /**
     * Extracted a method to handle the common RCDATA, RAWTEXT, and script-data end tag name states.
     */
    public static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        // ... (rest of the method remains the same)
    }

    /**
     * Extracted a method to handle the internal subset of a doctype in XML mode.
     */
    public static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        // ... (rest of the method remains the same)
    }

    // ... (rest of the class remains the same)
}