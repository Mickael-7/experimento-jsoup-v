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
            handleCommonState(t, r, Data);
        }
    },
    DataWhitespace {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataWhitespace(t, r);
        }
    },
    CharacterReferenceInData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    },
    Rcdata {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommonState(t, r, Rcdata);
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
            handlePlainText(t, r);
        }
    },
    TagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleTagOpen(t, r);
        }
    },
    EndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleEndTagOpen(t, r);
        }
    },
    TagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleTagName(t, r);
        }
    },
    RcdataLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleRcdataLessthanSign(t, r);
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
            handleRawtextLessthanSign(t, r);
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
            handleScriptDataLessthanSign(t, r);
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
            handleScriptDataEscapeStart(t, r);
        }
    },
    ScriptDataEscapeStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapeStartDash(t, r);
        }
    },
    ScriptDataEscaped {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscaped(t, r);
        }
    },
    ScriptDataEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedDash(t, r);
        }
    },
    ScriptDataEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedDashDash(t, r);
        }
    },
    ScriptDataEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataEscapedLessthanSign(t, r);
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
            handleScriptDataDoubleEscaped(t, r);
        }
    },
    ScriptDataDoubleEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedDash(t, r);
        }
    },
    ScriptDataDoubleEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedDashDash(t, r);
        }
    },
    ScriptDataDoubleEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleScriptDataDoubleEscapedLessthanSign(t, r);
        }
    },
    ScriptDataDoubleEscapeEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataDoubleEscapeTag(t, r, ScriptDataEscaped, ScriptDataDoubleEscaped);
        }
    },
    BeforeAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBeforeAttributeName(t, r);
        }
    },
    AttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeName(t, r);
        }
    },
    AfterAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterAttributeName(t, r);
        }
    },
    BeforeAttributeValue {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBeforeAttributeValue(t, r);
        }
    },
    AttributeValue_doubleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValue_doubleQuoted(t, r);
        }
    },
    AttributeValue_singleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValue_singleQuoted(t, r);
        }
    },
    AttributeValue_unquoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAttributeValue_unquoted(t, r);
        }
    },
    AfterAttributeValue_quoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterAttributeValue_quoted(t, r);
        }
    },
    SelfClosingStartTag {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleSelfClosingStartTag(t, r);
        }
    },
    BogusComment {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleBogusComment(t, r);
        }
    },
    MarkupDeclarationOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleMarkupDeclarationOpen(t, r);
        }
    },
    ProcessingInstructionOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionOpen(t, r);
        }
    },
    ProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionTarget(t, r);
        }
    },
    AfterProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleAfterProcessingInstructionTarget(t, r);
        }
    },
    ProcessingInstructionData {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionData(t, r);
        }
    },
    ProcessingInstructionQuestionable {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleProcessingInstructionQuestionable(t, r);
        }
    },
    CommentStart {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentStart(t, r);
        }
    },
    CommentStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentStartDash(t, r);
        }
    },
    Comment {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleComment(t, r);
        }
    },
    CommentEndDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentEndDash(t, r);
        }
    },
    CommentEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentEnd(t, r);
        }
    },
    CommentEndBang {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleCommentEndBang(t, r);
        }
    },
    Doctype {
        @Override void read