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
            readData(t, r);
        }
    },
    DataWhitespace {
        @Override void read(Tokeniser t, CharacterReader r) {
            readDataWhitespace(t, r);
        }
    },
    CharacterReferenceInData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    },
    Rcdata {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRcdata(t, r);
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
            readPlainText(t, r);
        }
    },
    TagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readTagOpen(t, r);
        }
    },
    EndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readEndTagOpen(t, r);
        }
    },
    TagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            readTagName(t, r);
        }
    },
    RcdataLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRcdataLessthanSign(t, r);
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
            readRawtextLessthanSign(t, r);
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
            readScriptDataLessthanSign(t, r);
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
            readScriptDataEscapeStart(t, r);
        }
    },
    ScriptDataEscapeStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            readScriptDataEscapeStartDash(t, r);
        }
    },
    ScriptDataEscaped {
        @Override void read(Tokeniser t, CharacterReader r) {
            readScriptDataEscaped(t, r);
        }
    },
    ScriptDataEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            readScriptDataEscapedDash(t, r);
        }
    },
    ScriptDataEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            readScriptDataEscapedDashDash(t, r);
        }
    },
    ScriptDataEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            readScriptDataEscapedLessthanSign(t, r);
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
            readScriptDataDoubleEscaped(t, r);
        }
    },
    ScriptDataDoubleEscapedDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            readScriptDataDoubleEscapedDash(t, r);
        }
    },
    ScriptDataDoubleEscapedDashDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            readScriptDataDoubleEscapedDashDash(t, r);
        }
    },
    ScriptDataDoubleEscapedLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            readScriptDataDoubleEscapedLessthanSign(t, r);
        }
    },
    ScriptDataDoubleEscapeEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataDoubleEscapeTag(t, r, ScriptDataEscaped, ScriptDataDoubleEscaped);
        }
    },
    BeforeAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            readBeforeAttributeName(t, r);
        }
    },
    AttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            readAttributeName(t, r);
        }
    },
    AfterAttributeName {
        @Override void read(Tokeniser t, CharacterReader r) {
            readAfterAttributeName(t, r);
        }
    },
    BeforeAttributeValue {
        @Override void read(Tokeniser t, CharacterReader r) {
            readBeforeAttributeValue(t, r);
        }
    },
    AttributeValue_doubleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            readAttributeValue_doubleQuoted(t, r);
        }
    },
    AttributeValue_singleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            readAttributeValue_singleQuoted(t, r);
        }
    },
    AttributeValue_unquoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            readAttributeValue_unquoted(t, r);
        }
    },
    AfterAttributeValue_quoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            readAfterAttributeValue_quoted(t, r);
        }
    },
    SelfClosingStartTag {
        @Override void read(Tokeniser t, CharacterReader r) {
            readSelfClosingStartTag(t, r);
        }
    },
    BogusComment {
        @Override void read(Tokeniser t, CharacterReader r) {
            readBogusComment(t, r);
        }
    },
    MarkupDeclarationOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readMarkupDeclarationOpen(t, r);
        }
    },
    ProcessingInstructionOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readProcessingInstructionOpen(t, r);
        }
    },
    ProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            readProcessingInstructionTarget(t, r);
        }
    },
    AfterProcessingInstructionTarget {
        @Override void read(Tokeniser t, CharacterReader r) {
            readAfterProcessingInstructionTarget(t, r);
        }
    },
    ProcessingInstructionData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readProcessingInstructionData(t, r);
        }
    },
    ProcessingInstructionQuestionable {
        @Override void read(Tokeniser t, CharacterReader r) {
            readProcessingInstructionQuestionable(t, r);
        }
    },
    CommentStart {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCommentStart(t, r);
        }
    },
    CommentStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCommentStartDash(t, r);
        }
    },
    Comment {
        @Override void read(Tokeniser t, CharacterReader r) {
            readComment(t, r);
        }
    },
    CommentEndDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCommentEndDash(t, r);
        }
    },
    CommentEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCommentEnd(t, r);
        }
    },
    CommentEndBang {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCommentEndBang(t, r);
        }
    },
    Doctype {
        @Override void read(Tokeniser t, Character