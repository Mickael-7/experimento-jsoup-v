package org.jsoup.parser;

import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.DocumentType;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;

/**
 * States and transition activations for the Tokeniser.
 */
enum TokeniserState {
    Data {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataState(t, r);
        }
    },
    DataWhitespace {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataWhitespaceState(t, r);
        }
    },
    CharacterReferenceInData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    },
    Rcdata {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleRcdataState(t, r);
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
            handlePlainTextState(t, r);
        }
    },
    TagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleTagOpenState(t, r);
        }
    },
    EndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleEndTagOpenState(t, r);
        }
    },
    TagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleTagNameState(t, r);
        }
    },
    RcdataLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleRcdataLessthanSignState(t, r);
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
            handleRawtextLessthanSignState(t, r);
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
            handleScriptDataLessthanSignState(t, r);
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
            handleScriptDataEscapeStartState(t, r);
        }
    },
    ScriptDataEscapeStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapeStartDashState(t, r);
        }
    },
    ScriptDataEscaped {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedState(t, r);
        }
    },
    ScriptDataEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedDashState(t, r);
        }
    },
    ScriptDataEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedDashDashState(t, r);
        }
    },
    ScriptDataEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedLessthanSignState(t, r);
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
            handleScriptDataDoubleEscapedState(t, r);
        }
    },
    ScriptDataDoubleEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedDashState(t, r);
        }
    },
    ScriptDataDoubleEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedDashDashState(t, r);
        }
    },
    ScriptDataDoubleEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedLessthanSignState(t, r);
        }
    },
    ScriptDataDoubleEscapeEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataDoubleEscapeTag(t, r, ScriptDataEscaped, ScriptDataDoubleEscaped);
        }
    },
    BeforeAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBeforeAttributeNameState(t, r);
        }
    },
    AttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeNameState(t, r);
        }
    },
    AfterAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterAttributeNameState(t, r);
        }
    },
    BeforeAttributeValue {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBeforeAttributeValueState(t, r);
        }
    },
    AttributeValue_doubleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValueDoubleQuotedState(t, r);
        }
    },
    AttributeValue_singleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValueSingleQuotedState(t, r);
        }
    },
    AttributeValue_unquoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValueUnquotedState(t, r);
        }
    },
    AfterAttributeValue_quoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterAttributeValueQuotedState(t, r);
        }
    },
    SelfClosingStartTag {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleSelfClosingStartTagState(t, r);
        }
    },
    BogusComment {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBogusCommentState(t, r);
        }
    },
    MarkupDeclarationOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleMarkupDeclarationOpenState(t, r);
        }
    },
    ProcessingInstructionOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionOpenState(t, r);
        }
    },
    ProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionTargetState(t, r);
        }
    },
    AfterProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterProcessingInstructionTargetState(t, r);
        }
    },
    ProcessingInstructionData {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionDataState(t, r);
        }
    },
    ProcessingInstructionQuestionable {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionQuestionableState(t, r);
        }
    },
    CommentStart {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentStartState(t, r);
        }
    },
    CommentStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentStartDashState(t, r);
        }
    },
    Comment {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentState(t, r);
        }
    },
    CommentEndDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentEndDashState(t, r);
        }
    },
    CommentEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentEndState(t, r