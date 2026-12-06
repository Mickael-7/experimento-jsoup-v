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
    // ... (remained the same)

    // New method for handling end tags
    protected void handleEndTag(Tokeniser t, CharacterReader r, String tagName) {
        t.tagPending.appendTagName(tagName);
        t.transition(Data);
    }

    // ... (remained the same)

    // New method for reading character references
    protected void readCharRef(Tokeniser t, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(advance);
    }

    // ... (remained the same)

    /**
     * Reads an XML doctype internal subset as opaque text so it can be re-emitted without parsing declarations.
     * Only used when in XML mode; HTML spec will drop these as Bogus.
     */
    private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        // ... (remained the same)
    }

    /**
     * Starts a text end tag candidate, or returns to its text state.
     */
    private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
        // ... (remained the same)
    }

    /**
     * Handles the common RCDATA, RAWTEXT, and script-data end tag name states.
     */
    private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        // ... (remained the same)
    }

    /**
     * Test if the character may extend a configured custom text tag name.
     */
    private static boolean isCustomEndTagNameChar(char c) {
        // ... (remained the same)
    }

    /**
     * Tests whether this character separates a processing-instruction target and data in the current syntax.
     */
    private static boolean isProcessingInstructionWhitespace(Tokeniser tokeniser, char c) {
        // ... (remained the same)
    }

    /**
     * Returns whether this character may continue an HTML processing instruction target.
     */
    private static boolean isHtmlProcessingInstructionTarget(char c) {
        // ... (remained the same)
    }

    /**
     * Reads an XML doctype internal subset as opaque text so it can be re-emitted without parsing declarations.
     * Only used when in XML mode; HTML spec will drop these as Bogus.
     */
    private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        // ... (remained the same)
    }

    /**
     * Handles the common RCDATA, RAWTEXT, and script-data double escaped tag states.
     */
    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        // ... (remained the same)
    }

    // ... (remained the same)

    @Override
    void read(Tokeniser t, CharacterReader r) {
        switch (this) {
            case Data:
                // ... (remained the same)
                break;
            case DataWhitespace:
                // ... (remained the same)
                break;
            case CharacterReferenceInData:
                readCharRef(t, Data);
                break;
            case Rcdata:
                // ... (remained the same)
                break;
            case CharacterReferenceInRcdata:
                readCharRef(t, Rcdata);
                break;
            case Rawtext:
                // ... (remained the same)
                break;
            case ScriptData:
                // ... (remained the same)
                break;
            case PLAINTEXT:
                // ... (remained the same)
                break;
            case TagOpen:
                // ... (remained the same)
                break;
            case EndTagOpen:
                // ... (remained the same)
                break;
            case TagName:
                // ... (remained the same)
                break;
            case RcdataLessthanSign:
                // ... (remained the same)
                break;
            case RCDATAEndTagOpen:
                readEndTag(t, r, RCDATAEndTagName, Rcdata);
                break;
            case RCDATAEndTagName:
                handleDataEndTag(t, r, Rcdata);
                break;
            case RawtextLessthanSign:
                // ... (remained the same)
                break;
            case RawtextEndTagOpen:
                readEndTag(t, r, RawtextEndTagName, Rawtext);
                break;
            case RawtextEndTagName:
                handleDataEndTag(t, r, Rawtext);
                break;
            case ScriptDataLessthanSign:
                // ... (remained the same)
                break;
            case ScriptDataEndTagOpen:
                readEndTag(t, r, ScriptDataEndTagName, ScriptData);
                break;
            case ScriptDataEndTagName:
                handleDataEndTag(t, r, ScriptData);
                break;
            case ScriptDataEscapeStart:
                // ... (remained the same)
                break;
            case ScriptDataEscapeStartDash:
                // ... (remained the same)
                break;
            case ScriptDataEscaped:
                // ... (remained the same)
                break;
            case ScriptDataEscapedDash:
                // ... (remained the same)
                break;
            case ScriptDataEscapedDashDash:
                // ... (remained the same)
                break;
            case ScriptDataEscapedLessthanSign:
                // ... (remained the same)
                break;
            case ScriptDataEscapedEndTagOpen:
                readEndTag(t, r, ScriptDataEscapedEndTagName, ScriptDataEscaped);
                break;
            case ScriptDataEscapedEndTagName:
                handleDataEndTag(t, r, ScriptDataEscaped);
                break;
            case ScriptDataDoubleEscapeStart:
                // ... (remained the same)
                break;
            case ScriptDataDoubleEscaped:
                // ... (remained the same)
                break;
            case ScriptDataDoubleEscapedDash:
                // ... (remained the same)
                break;
            case ScriptDataDoubleEscapedDashDash:
                // ... (remained the same)
                break;
            case ScriptDataDoubleEscapedLessthanSign:
                // ... (remained the same)
                break;
            case ScriptDataDoubleEscapeEnd:
                readEndTag(t, r, ScriptDataEscaped, ScriptDataDoubleEscaped);
                break;
            case BeforeAttributeName:
                // ... (remained the same)
                break;
            case AttributeName:
                // ... (remained the same)
                break;
            case AfterAttributeName:
                // ... (remained the same)
                break;
            case BeforeAttributeValue:
                // ... (remained the same)
                break;
            case AttributeValue_doubleQuoted:
                // ... (remained the same)
                break;
            case AttributeValue_singleQuoted:
                // ... (remained the same)
                break;
            case AttributeValue_unquoted:
                // ... (remained the same)
                break;
            case AfterAttributeValue_quoted:
                // ... (remained the same)
                break;
            case SelfClosingStartTag:
                // ... (remained the same)
                break;
            case BogusComment:
                // ... (remained the same)
                break;
            case MarkupDeclarationOpen:
                // ... (remained the same)
                break;
            case ProcessingInstructionOpen:
                // ... (remained the same)
                break;
            case ProcessingInstructionTarget:
                // ... (remained the same)
                break;
            case AfterProcessingInstructionTarget:
                // ... (remained the same)
                break;
            case ProcessingInstructionData:
                // ... (remained the same)
                break;
            case ProcessingInstructionQuestionable:
                // ... (remained the same)
                break;
            case CommentStart:
                // ... (remained the same)
                break;
            case CommentStartDash:
                // ... (remained the same)
                break;
            case Comment:
                // ... (remained the same)
                break;
            case CommentEndDash:
                // ... (remained the same)
                break;
            case CommentEnd:
                // ... (remained the same)
                break;
            case CommentEndBang:
                // ... (remained the same)
                break;
            case Doctype:
                // ... (remained the same)
                break;
            case BeforeDoctypeName:
                // ... (remained the same)
                break;
            case DoctypeName:
                // ... (remained the same)
                break;
            case AfterDoctypeName:
                // ... (remained the same)
                break;
            case AfterDoctypePublicKeyword:
                // ... (remained the same)
                break;
            case BeforeDoctypePublicIdentifier:
                // ... (remained the same)
                break;
            case DoctypePublicIdentifier_doubleQuoted:
                // ... (remained the same)
                break;
            case DoctypePublicIdentifier_singleQuoted:
                // ... (remained the same)
                break;
            case AfterDoctypePublicIdentifier:
                // ... (remained the same)
                break;
            case BetweenDoctypePublicAndSystemIdentifiers:
                // ... (remained the same)
                break;
            case AfterDoctypeSystemKeyword:
                // ... (remained the same)
                break