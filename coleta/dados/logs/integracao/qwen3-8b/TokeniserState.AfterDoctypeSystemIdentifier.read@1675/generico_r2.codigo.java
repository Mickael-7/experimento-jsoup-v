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
            handleDataState(t, r, Data);
        }
    },
    DataWhitespace {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataWhitespaceState(t, r, DataWhitespace);
        }
    },
    CharacterReferenceInData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    },
    Rcdata {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleRcdataState(t, r, Rcdata);
        }
    },
    CharacterReferenceInRcdata {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Rcdata);
        }
    },
    Rawtext {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, Rawtext, RawtextLessthanSign);
        }
    },
    ScriptData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, ScriptData, ScriptDataLessthanSign);
        }
    },
    PLAINTEXT {
        @Override void read(Tokeniser t, CharacterReader r) {
            handlePlainTextState(t, r, PLAINTEXT);
        }
    },
    TagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleTagOpenState(t, r, TagOpen);
        }
    },
    EndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleEndTagOpenState(t, r, EndTagOpen);
        }
    },
    TagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleTagNameState(t, r, TagName);
        }
    },
    RcdataLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleRcdataLessthanSignState(t, r, RcdataLessthanSign);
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
            handleRawtextLessthanSignState(t, r, RawtextLessthanSign);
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
            handleScriptDataLessthanSignState(t, r, ScriptDataLessthanSign);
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
            handleScriptDataEscapeStartState(t, r, ScriptDataEscapeStart);
        }
    },
    ScriptDataEscapeStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapeStartDashState(t, r, ScriptDataEscapeStartDash);
        }
    },
    ScriptDataEscaped {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedState(t, r, ScriptDataEscaped);
        }
    },
    ScriptDataEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedDashState(t, r, ScriptDataEscapedDash);
        }
    },
    ScriptDataEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedDashDashState(t, r, ScriptDataEscapedDashDash);
        }
    },
    ScriptDataEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedLessthanSignState(t, r, ScriptDataEscapedLessthanSign);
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
            handleScriptDataDoubleEscapedState(t, r, ScriptDataDoubleEscaped);
        }
    },
    ScriptDataDoubleEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedDashState(t, r, ScriptDataDoubleEscapedDash);
        }
    },
    ScriptDataDoubleEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedDashDashState(t, r, ScriptDataDoubleEscapedDashDash);
        }
    },
    ScriptDataDoubleEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedLessthanSignState(t, r, ScriptDataDoubleEscapedLessthanSign);
        }
    },
    ScriptDataDoubleEscapeEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataDoubleEscapeTag(t, r, ScriptDataEscaped, ScriptDataDoubleEscaped);
        }
    },
    BeforeAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBeforeAttributeNameState(t, r, BeforeAttributeName);
        }
    },
    AttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeNameState(t, r, AttributeName);
        }
    },
    AfterAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterAttributeNameState(t, r, AfterAttributeName);
        }
    },
    BeforeAttributeValue {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBeforeAttributeValueState(t, r, BeforeAttributeValue);
        }
    },
    AttributeValue_doubleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValue_doubleQuotedState(t, r, AttributeValue_doubleQuoted);
        }
    },
    AttributeValue_singleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValue_singleQuotedState(t, r, AttributeValue_singleQuoted);
        }
    },
    AttributeValue_unquoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValue_unquotedState(t, r, AttributeValue_unquoted);
        }
    },
    AfterAttributeValue_quoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterAttributeValue_quotedState(t, r, AfterAttributeValue_quoted);
        }
    },
    SelfClosingStartTag {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleSelfClosingStartTagState(t, r, SelfClosingStartTag);
        }
    },
    BogusComment {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBogusCommentState(t, r, BogusComment);
        }
    },
    MarkupDeclarationOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleMarkupDeclarationOpenState(t, r, MarkupDeclarationOpen);
        }
    },
    ProcessingInstructionOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionOpenState(t, r, ProcessingInstructionOpen);
        }
    },
    ProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionTargetState(t, r, ProcessingInstructionTarget);
        }
    },
    AfterProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterProcessingInstructionTargetState(t, r, AfterProcessingInstructionTarget);
        }
    },
    ProcessingInstructionData {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionDataState(t, r, ProcessingInstructionData);
        }
    },
    ProcessingInstructionQuestionable {
        @Override void read(Tokeniser t, CharacterReader r)