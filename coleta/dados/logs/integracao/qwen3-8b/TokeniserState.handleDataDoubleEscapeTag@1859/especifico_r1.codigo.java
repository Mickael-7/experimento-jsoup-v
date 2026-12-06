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
    Data {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataTransition(t, r, Data);
        }
    },
    DataWhitespace {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataWhitespaceTransition(t, r);
        }
    },
    CharacterReferenceInData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    },
    Rcdata {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataTransition(t, r, Rcdata);
        }
    },
    CharacterReferenceInRcdata {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Rcdata);
        }
    },
    Rawtext {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, this, RawtextLessthanSign);
        }
    },
    ScriptData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, this, ScriptDataLessthanSign);
        }
    },
    PLAINTEXT {
        @Override void read(Tokeniser t, CharacterReader r) {
            handlePlainTextTransition(t, r);
        }
    },
    TagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleTagOpenTransition(t, r);
        }
    },
    EndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleEndTagOpenTransition(t, r);
        }
    },
    TagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleTagNameTransition(t, r);
        }
    },
    RcdataLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleRcdataLessthanSignTransition(t, r);
        }
    },
    RCDATAEndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, RCDATAEndTagName, Rcdata);
        }
    },
    RCDATAEndTagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, Rcdata);
        }
    },
    RawtextLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleRawtextLessthanSignTransition(t, r);
        }
    },
    RawtextEndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, RawtextEndTagName, Rawtext);
        }
    },
    RawtextEndTagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, Rawtext);
        }
    },
    ScriptDataLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataLessthanSignTransition(t, r);
        }
    },
    ScriptDataEndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, ScriptDataEndTagName, ScriptData);
        }
    },
    ScriptDataEndTagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, ScriptData);
        }
    },
    ScriptDataEscapeStart {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapeStartTransition(t, r);
        }
    },
    ScriptDataEscapeStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapeStartDashTransition(t, r);
        }
    },
    ScriptDataEscaped {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedTransition(t, r);
        }
    },
    ScriptDataEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedDashTransition(t, r);
        }
    },
    ScriptDataEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedDashDashTransition(t, r);
        }
    },
    ScriptDataEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedLessthanSignTransition(t, r);
        }
    },
    ScriptDataEscapedEndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, ScriptDataEscapedEndTagName, ScriptDataEscaped);
        }
    },
    ScriptDataEscapedEndTagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, ScriptDataEscaped);
        }
    },
    ScriptDataDoubleEscapeStart {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataDoubleEscapeTag(t, r, ScriptDataDoubleEscaped, ScriptDataEscaped);
        }
    },
    ScriptDataDoubleEscaped {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedTransition(t, r);
        }
    },
    ScriptDataDoubleEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedDashTransition(t, r);
        }
    },
    ScriptDataDoubleEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedDashDashTransition(t, r);
        }
    },
    ScriptDataDoubleEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedLessthanSignTransition(t, r);
        }
    },
    ScriptDataDoubleEscapeEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataDoubleEscapeTag(t, r, ScriptDataEscaped, ScriptDataDoubleEscaped);
        }
    },
    BeforeAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBeforeAttributeNameTransition(t, r);
        }
    },
    AttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeNameTransition(t, r);
        }
    },
    AfterAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterAttributeNameTransition(t, r);
        }
    },
    BeforeAttributeValue {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBeforeAttributeValueTransition(t, r);
        }
    },
    AttributeValue_doubleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValueDoubleQuotedTransition(t, r);
        }
    },
    AttributeValue_singleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValueSingleQuotedTransition(t, r);
        }
    },
    AttributeValue_unquoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValueUnquotedTransition(t, r);
        }
    },
    AfterAttributeValue_quoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterAttributeValueQuotedTransition(t, r);
        }
    },
    SelfClosingStartTag {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleSelfClosingStartTagTransition(t, r);
        }
    },
    BogusComment {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBogusCommentTransition(t, r);
        }
    },
    MarkupDeclarationOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleMarkupDeclarationOpenTransition(t, r);
        }
    },
    ProcessingInstructionOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionOpenTransition(t, r);
        }
    },
    ProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionTargetTransition(t, r);
        }
    },
    AfterProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterProcessingInstructionTargetTransition(t, r);
        }
    },
    ProcessingInstructionData {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionDataTransition(t, r);
        }
    },
    ProcessingInstructionQuestionable {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionQuestionableTransition(t, r);
        }
    },
    CommentStart {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentStartTransition(t, r);
        }
    },
    CommentStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentStartDashTransition(t, r);
        }
    },
    Comment {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentTransition(t, r);
        }
    },
    CommentEndDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentEndDashTransition(t, r);
        }
    },
    CommentEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentEndTransition(t, r);
        }
    },
    Comment