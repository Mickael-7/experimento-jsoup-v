private static final String DATA_STATE = "Data";
private static final String DATA_WHITESPACE_STATE = "DataWhitespace";
private static final String CHARACTER_REFERENCE_IN_DATA_STATE = "CharacterReferenceInData";
private static final String RCDATA_STATE = "Rcdata";
private static final String CHARACTER_REFERENCE_IN_RCDATA_STATE = "CharacterReferenceInRcdata";
private static final String RAWTEXT_STATE = "Rawtext";
private static final String SCRIPT_DATA_STATE = "ScriptData";
private static final String PLAINTEXT_STATE = "PLAINTEXT";
private static final String TAG_OPEN_STATE = "TagOpen";
private static final String END_TAG_OPEN_STATE = "EndTagOpen";
private static final String TAG_NAME_STATE = "TagName";
private static final String RCDATA_LESSTHAN_SIGN_STATE = "RcdataLessthanSign";
private static final String RCDATA_END_TAG_OPEN_STATE = "RCDATAEndTagOpen";
private static final String RCDATA_END_TAG_NAME_STATE = "RCDATAEndTagName";
private static final String RAWTEXT_LESSTHAN_SIGN_STATE = "RawtextLessthanSign";
private static final String RAWTEXT_END_TAG_OPEN_STATE = "RawtextEndTagOpen";
private static final String RAWTEXT_END_TAG_NAME_STATE = "RawtextEndTagName";
private static final String SCRIPT_DATA_LESSTHAN_SIGN_STATE = "ScriptDataLessthanSign";
private static final String SCRIPT_DATA_END_TAG_OPEN_STATE = "ScriptDataEndTagOpen";
private static final String SCRIPT_DATA_END_TAG_NAME_STATE = "ScriptDataEndTagName";
private static final String SCRIPT_DATA_ESCAPE_START_STATE = "ScriptDataEscapeStart";
private static final String SCRIPT_DATA_ESCAPE_START_DASH_STATE = "ScriptDataEscapeStartDash";
private static final String SCRIPT_DATA_ESCAPED_STATE = "ScriptDataEscaped";
private static final String SCRIPT_DATA_ESCAPED_DASH_STATE = "ScriptDataEscapedDash";
private static final String SCRIPT_DATA_ESCAPED_DASH_DASH_STATE = "ScriptDataEscapedDashDash";
private static final String SCRIPT_DATA_ESCAPED_LESSTHAN_SIGN_STATE = "ScriptDataEscapedLessthanSign";
private static final String SCRIPT_DATA_DOUBLE_ESCAPE_START_STATE = "ScriptDataDoubleEscapeStart";
private static final String SCRIPT_DATA_DOUBLE_ESCAPE_STATE = "ScriptDataDoubleEscaped";
private static final String SCRIPT_DATA_DOUBLE_ESCAPE_DASH_STATE = "ScriptDataDoubleEscapedDash";
private static final String SCRIPT_DATA_DOUBLE_ESCAPE_DASH_DASH_STATE = "ScriptDataDoubleEscapedDashDash";
private static final String SCRIPT_DATA_DOUBLE_ESCAPE_LESSTHAN_SIGN_STATE = "ScriptDataDoubleEscapedLessthanSign";
private static final String SCRIPT_DATA_DOUBLE_ESCAPE_END_STATE = "ScriptDataDoubleEscapeEnd";
private static final String BEFORE_ATTRIBUTE_NAME_STATE = "BeforeAttributeName";
private static final String ATTRIBUTE_NAME_STATE = "AttributeName";
private static final String AFTER_ATTRIBUTE_NAME_STATE = "AfterAttributeName";
private static final String BEFORE_ATTRIBUTE_VALUE_STATE = "BeforeAttributeValue";
private static final String ATTRIBUTE_VALUE_DOUBLE_QUOTED_STATE = "AttributeValue_doubleQuoted";
private static final String ATTRIBUTE_VALUE_SINGLE_QUOTED_STATE = "AttributeValue_singleQuoted";
private static final String ATTRIBUTE_VALUE_UNQUOTED_STATE = "AttributeValue_unquoted";
private static final String AFTER_ATTRIBUTE_VALUE_QUOTED_STATE = "AfterAttributeValue_quoted";
private static final String SELF_CLOSING_START_TAG_STATE = "SelfClosingStartTag";
private static final String BOGUS_COMMENT_STATE = "BogusComment";
private static final String MARKUP_DECLARATION_OPEN_STATE = "MarkupDeclarationOpen";
private static final String PROCESSING_INSTRUCTION_OPEN_STATE = "ProcessingInstructionOpen";
private static final String PROCESSING_INSTRUCTION_TARGET_STATE = "ProcessingInstructionTarget";
private static final String PROCESSING_INSTRUCTION_DATA_STATE = "ProcessingInstructionData";
private static final String PROCESSING_INSTRUCTION_QUESTIONABLE_STATE = "ProcessingInstructionQuestionable";
private static final String COMMENT_START_STATE = "CommentStart";
private static final String COMMENT_END_STATE = "CommentEnd";
private static final String COMMENT_END_DASH_STATE = "CommentEndDash";
private static final String COMMENT_END_BANG_STATE = "CommentEndBang";
private static final String DOCTYPE_STATE = "Doctype";
private static final String BEFORE_DOCTYPE_NAME_STATE = "BeforeDoctypeName";
private static final String DOCTYPE_NAME_STATE = "DoctypeName";
private static final String AFTER_DOCTYPE_NAME_STATE = "AfterDoctypeName";
private static final String BETWEEN_DOCTYPE_PUBLIC_AND_SYSTEM_IDENTIFIERS_STATE = "BetweenDoctypePublicAndSystemIdentifiers";
private static final String AFTER_DOCTYPE_PUBLIC_KEYWORD_STATE = "AfterDoctypePublicKeyword";
private static final String BEFORE_DOCTYPE_PUBLIC_IDENTIFIER_STATE = "BeforeDoctypePublicIdentifier";
private static final String DOCTYPE_PUBLIC_IDENTIFIER_DOUBLE_QUOTED_STATE = "DoctypePublicIdentifier_doubleQuoted";
private static final String DOCTYPE_PUBLIC_IDENTIFIER_SINGLE_QUOTED_STATE = "DoctypePublicIdentifier_singleQuoted";
private static final String AFTER_DOCTYPE_PUBLIC_IDENTIFIER_STATE = "AfterDoctypePublicIdentifier";
private static final String AFTER_DOCTYPE_SYSTEM_KEYWORD_STATE = "AfterDoctypeSystemKeyword";
private static final String BEFORE_DOCTYPE_SYSTEM_IDENTIFIER_STATE = "BeforeDoctypeSystemIdentifier";
private static final String DOCTYPE_SYSTEM_IDENTIFIER_DOUBLE_QUOTED_STATE = "DoctypeSystemIdentifier_doubleQuoted";
private static final String DOCTYPE_SYSTEM_IDENTIFIER_SINGLE_QUOTED_STATE = "DoctypeSystemIdentifier_singleQuoted";
private static final String AFTER_DOCTYPE_SYSTEM_IDENTIFIER_STATE = "AfterDoctypeSystemIdentifier";
private static final String BOGUS_DOCTYPE_STATE = "BogusDoctype";
private static final String DOCTYPE_INTERNAL_SUBSET_STATE = "DoctypeInternalSubset";
private static final String CDATA_SECTION_STATE = "CdataSection";

private static final char[] attributeNameCharsSorted = new char[]{'\t', '\n', '\f', '\r', ' ', '"', '\'', '/', '<', '=', '>', '?'};
private static final char[] attributeValueUnquoted = new char[]{nullChar, '\t', '\n', '\f', '\r', ' ', '"', '&', '\'', '<', '=', '>', '`'};

private static final String DATA = "Data";
private static final String DATA_WHITESPACE = "DataWhitespace";

// ...

void read(Tokeniser t, CharacterReader r) {
    switch (t.state) {
        case DATA:
            readData(t, r);
            break;
        case DATA_WHITESPACE:
            readDataWhitespace(t, r);
            break;
        // ...
    }
}

private static void readData(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CHARACTER_REFERENCE_IN_DATA_STATE);
            break;
        case '<':
            t.advanceTransition(TAG_OPEN_STATE);
            break;
        // ...
    }
}

private static void readDataWhitespace(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readCharacterReferenceInData(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readRcdata(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readTagName(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readEndTag(Tokeniser t, CharacterReader r, String endTagNameState, String textState) {
    // ...
}

// ...

private static void readScriptDataEscapeStart(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readScriptDataEscapeStartDash(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readScriptDataEscaped(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readScriptDataDoubleEscapeStart(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readScriptDataDoubleEscaped(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readBeforeAttributeName(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readAttributeName(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readAfterAttributeName(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readBeforeAttributeValue(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readAttributeValueDoubleQuoted(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readAttributeValueSingleQuoted(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readAttributeValueUnquoted(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readAfterAttributeValueQuoted(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readSelfClosingStartTag(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readBogusComment(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readMarkupDeclarationOpen(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readProcessingInstructionOpen(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readProcessingInstructionTarget(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readProcessingInstructionData(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readProcessingInstructionQuestionable(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static void readCommentStart(Tokeniser t, CharacterReader r) {
    // ...
}

// ...

private static