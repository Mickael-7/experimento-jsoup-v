private static final String[] STATE_NAMES = new String[] {
    "Data",
    "DataWhitespace",
    "CharacterReferenceInData",
    "Rcdata",
    "CharacterReferenceInRcdata",
    "Rawtext",
    "ScriptData",
    "PLAINTEXT",
    "TagOpen",
    "EndTagOpen",
    "TagName",
    "RcdataLessthanSign",
    "RCDATAEndTagOpen",
    "RCDATAEndTagName",
    "RawtextLessthanSign",
    "RawtextEndTagOpen",
    "RawtextEndTagName",
    "ScriptDataLessthanSign",
    "ScriptDataEndTagOpen",
    "ScriptDataEndTagName",
    "ScriptDataEscapeStart",
    "ScriptDataEscapeStartDash",
    "ScriptDataEscaped",
    "ScriptDataEscapedDash",
    "ScriptDataEscapedDashDash",
    "ScriptDataEscapedLessthanSign",
    "ScriptDataEscapedEndTagOpen",
    "ScriptDataEscapedEndTagName",
    "ScriptDataDoubleEscapeStart",
    "ScriptDataDoubleEscaped",
    "ScriptDataDoubleEscapedDash",
    "ScriptDataDoubleEscapedDashDash",
    "ScriptDataDoubleEscapedLessthanSign",
    "ScriptDataDoubleEscapeEnd",
    "BeforeAttributeName",
    "AttributeName",
    "AfterAttributeName",
    "BeforeAttributeValue",
    "AttributeValue_doubleQuoted",
    "AttributeValue_singleQuoted",
    "AttributeValue_unquoted",
    "AfterAttributeValue_quoted",
    "SelfClosingStartTag",
    "BogusComment",
    "MarkupDeclarationOpen",
    "ProcessingInstructionOpen",
    "ProcessingInstructionTarget",
    "AfterProcessingInstructionTarget",
    "ProcessingInstructionData",
    "ProcessingInstructionQuestionable",
    "CommentStart",
    "CommentStartDash",
    "Comment",
    "CommentEndDash",
    "CommentEnd",
    "CommentEndBang",
    "Doctype",
    "BeforeDoctypeName",
    "DoctypeName",
    "AfterDoctypeName",
    "BetweenDoctypePublicAndSystemIdentifiers",
    "AfterDoctypePublicKeyword",
    "BeforeDoctypePublicIdentifier",
    "DoctypePublicIdentifier_doubleQuoted",
    "DoctypePublicIdentifier_singleQuoted",
    "AfterDoctypePublicIdentifier",
    "AfterDoctypeSystemKeyword",
    "BeforeDoctypeSystemIdentifier",
    "DoctypeSystemIdentifier_doubleQuoted",
    "DoctypeSystemIdentifier_singleQuoted",
    "AfterDoctypeSystemIdentifier",
    "BogusDoctype",
    "DoctypeInternalSubset",
    "CdataSection"
};

private static final TokeniserState[] TOKENISER_STATES = TokeniserState.values();

private void read(Tokeniser t, CharacterReader r) {
    String stateName = getStateName();
    int stateIndex = getEnumIndex(stateName);
    if (stateIndex == -1) {
        throw new RuntimeException("Unknown state name: " + stateName);
    }
    TokeniserState state = TOKENISER_STATES[stateIndex];
    state.read(t, r);
}

private String getStateName() {
    return STATE_NAMES[getEnumIndex(getCurrentState())];
}

private int getEnumIndex(String stateName) {
    for (int i = 0; i < STATE_NAMES.length; i++) {
        if (STATE_NAMES[i].equals(stateName)) {
            return i;
        }
    }
    return -1;
}

private TokeniserState getCurrentState() {
    return TOKENISER_STATES[getEnumIndex(getStateName())];
}