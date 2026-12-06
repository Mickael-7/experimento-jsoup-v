private static final String[] STATES = {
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

private static void read(Tokeniser t, CharacterReader r) {
    String state = t.state;

    switch (state) {
        case "Data":
            dataState(t, r);
            break;
        case "DataWhitespace":
            dataWhitespaceState(t, r);
            break;
        case "CharacterReferenceInData":
            characterReferenceInDataState(t, r);
            break;
        case "Rcdata":
            rcdataState(t, r);
            break;
        case "CharacterReferenceInRcdata":
            characterReferenceInRcdataState(t, r);
            break;
        case "Rawtext":
            rawtextState(t, r);
            break;
        case "ScriptData":
            scriptDataState(t, r);
            break;
        case "PLAINTEXT":
            plainTextState(t, r);
            break;
        case "TagOpen":
            tagOpenState(t, r);
            break;
        case "EndTagOpen":
            endTagOpenState(t, r);
            break;
        case "TagName":
            tagNameState(t, r);
            break;
        case "RcdataLessthanSign":
            rcdataLessthanSignState(t, r);
            break;
        case "RCDATAEndTagOpen":
            rcdataEndTagOpenState(t, r);
            break;
        case "RCDATAEndTagName":
            rcdataEndTagNameState(t, r);
            break;
        case "RawtextLessthanSign":
            rawtextLessthanSignState(t, r);
            break;
        case "RawtextEndTagOpen":
            rawtextEndTagOpenState(t, r);
            break;
        case "RawtextEndTagName":
            rawtextEndTagNameState(t, r);
            break;
        case "ScriptDataLessthanSign":
            scriptDataLessthanSignState(t, r);
            break;
        case "ScriptDataEndTagOpen":
            scriptDataEndTagOpenState(t, r);
            break;
        case "ScriptDataEndTagName":
            scriptDataEndTagNameState(t, r);
            break;
        case "ScriptDataEscapeStart":
            scriptDataEscapeStartState(t, r);
            break;
        case "ScriptDataEscapeStartDash":
            scriptDataEscapeStartDashState(t, r);
            break;
        case "ScriptDataEscaped":
            scriptDataEscapedState(t, r);
            break;
        case "ScriptDataEscapedDash":
            scriptDataEscapedDashState(t, r);
            break;
        case "ScriptDataEscapedDashDash":
            scriptDataEscapedDashDashState(t, r);
            break;
        case "ScriptDataEscapedLessthanSign":
            scriptDataEscapedLessthanSignState(t, r);
            break;
        case "ScriptDataDoubleEscapeStart":
            scriptDataDoubleEscapeStartState(t, r);
            break;
        case "ScriptDataDoubleEscaped":
            scriptDataDoubleEscapedState(t, r);
            break;
        case "ScriptDataDoubleEscapedDash":
            scriptDataDoubleEscapedDashState(t, r);
            break;
        case "ScriptDataDoubleEscapedDashDash":
            scriptDataDoubleEscapedDashDashState(t, r);
            break;
        case "ScriptDataDoubleEscapedLessthanSign":
            scriptDataDoubleEscapedLessthanSignState(t, r);
            break;
        case "ScriptDataDoubleEscapeEnd":
            scriptDataDoubleEscapeEndState(t, r);
            break;
        case "BeforeAttributeName":
            beforeAttributeNameState(t, r);
            break;
        case "AttributeName":
            attributeNameState(t, r);
            break;
        case "AfterAttributeName":
            afterAttributeNameState(t, r);
            break;
        case "BeforeAttributeValue":
            beforeAttributeValueState(t, r);
            break;
        case "AttributeValue_doubleQuoted":
            attributeValueDoubleQuotedState(t, r);
            break;
        case "AttributeValue_singleQuoted":
            attributeValueSingleQuotedState(t, r);
            break;
        case "AttributeValue_unquoted":
            attributeValueUnquotedState(t, r);
            break;
        case "AfterAttributeValue_quoted":
            afterAttributeValueQuotedState(t, r);
            break;
        case "SelfClosingStartTag":
            selfClosingStartTagState(t, r);
            break;
        case "BogusComment":
            bogusCommentState(t, r);
            break;
        case "MarkupDeclarationOpen":
            markupDeclarationOpenState(t, r);
            break;
        case "ProcessingInstructionOpen":
            processingInstructionOpenState(t, r);
            break;
        case "ProcessingInstructionTarget":
            processingInstructionTargetState(t, r);
            break;
        case "AfterProcessingInstructionTarget":
            afterProcessingInstructionTargetState(t, r);
            break;
        case "ProcessingInstructionData":
            processingInstructionDataState(t, r);
            break;
        case "ProcessingInstructionQuestionable":
            processingInstructionQuestionableState(t, r);
            break;
        case "CommentStart":
            commentStartState(t, r);
            break;
        case "CommentStartDash":
            commentStartDashState(t, r);
            break;
        case "Comment":
            commentState(t, r);
            break;
        case "CommentEndDash":
            commentEndDashState(t, r);
            break;
        case "CommentEnd":
            commentEndState(t, r);
            break;
        case "CommentEndBang":
            commentEndBangState(t, r);
            break;
        case "Doctype":
            doctypeState(t, r);
            break;
        case "BeforeDoctypeName":
            beforeDoctypeNameState(t, r);
            break;
        case "DoctypeName":
            doctypeNameState(t, r);
            break;
        case "AfterDoctypeName":
            afterDoctypeNameState(t, r);
            break;
        case "BetweenDoctypePublicAndSystemIdentifiers":
            betweenDoctypePublicAndSystemIdentifiersState(t, r);
            break;
        case "AfterDoctypePublicKeyword":
            afterDoctypePublicKeywordState(t, r);
            break;
        case "BeforeDoctypePublicIdentifier":
            beforeDoctypePublicIdentifierState(t, r);
            break;
        case "DoctypePublicIdentifier_doubleQuoted":
            doctypePublicIdentifierDoubleQuotedState(t, r);
            break;
        case "DoctypePublicIdentifier_singleQuoted":
            doctypePublicIdentifierSingleQuotedState(t, r);
            break;
        case "AfterDoctypePublicIdentifier":
            afterDoctypePublicIdentifierState(t, r);
            break;
        case "AfterDoctypeSystemKeyword":
            afterDoctypeSystemKeywordState(t, r);
            break;
        case "BeforeDoctypeSystemIdentifier":
            beforeDoctypeSystemIdentifierState(t, r);
            break;
        case "DoctypeSystemIdentifier_doubleQuoted":
            doctypeSystemIdentifierDoubleQuotedState(t, r);
            break;
        case "DoctypeSystemIdentifier_singleQuoted":
            doctypeSystemIdentifierSingleQuotedState(t, r);
            break;
        case "AfterDoctypeSystemIdentifier":
            afterDoctypeSystemIdentifierState(t, r);
            break;
        case "BogusDoctype