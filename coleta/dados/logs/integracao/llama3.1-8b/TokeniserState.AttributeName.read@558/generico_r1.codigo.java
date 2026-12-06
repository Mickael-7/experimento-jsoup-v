private static final String DATA_STATE_ERROR_MESSAGE = "Unexpected character in data state";
private static final String DATA_WHITESPACE_STATE_ERROR_MESSAGE = "Unexpected character in data whitespace state";

private static final String CHARACTER_REFERENCE_IN_DATA_ERROR_MESSAGE = "Unexpected character in character reference in data state";
private static final String CHARACTER_REFERENCE_IN_RCDATA_ERROR_MESSAGE = "Unexpected character in character reference in rcdata state";
private static final String CHARACTER_REFERENCE_IN_ATTRIBUTE_VALUE_ERROR_MESSAGE = "Unexpected character in character reference in attribute value state";

private static final String TAG_OPEN_ERROR_MESSAGE = "Unexpected character in tag open state";
private static final String TAG_NAME_ERROR_MESSAGE = "Unexpected character in tag name state";
private static final String TAG_CLOSE_ERROR_MESSAGE = "Unexpected character in tag close state";

private static final String ATTRIBUTE_NAME_ERROR_MESSAGE = "Unexpected character in attribute name state";
private static final String ATTRIBUTE_VALUE_ERROR_MESSAGE = "Unexpected character in attribute value state";

private static final String DOCTYPE_ERROR_MESSAGE = "Unexpected character in doctype state";
private static final String DOCTYPE_PUBLIC_KEYWORD_ERROR_MESSAGE = "Unexpected character in doctype public keyword state";
private static final String DOCTYPE_PUBLIC_IDENTIFIER_ERROR_MESSAGE = "Unexpected character in doctype public identifier state";
private static final String DOCTYPE_SYSTEM_KEYWORD_ERROR_MESSAGE = "Unexpected character in doctype system keyword state";
private static final String DOCTYPE_SYSTEM_IDENTIFIER_ERROR_MESSAGE = "Unexpected character in doctype system identifier state";

private static final String PROCESSING_INSTRUCTION_ERROR_MESSAGE = "Unexpected character in processing instruction state";
private static final String PROCESSING_INSTRUCTION_TARGET_ERROR_MESSAGE = "Unexpected character in processing instruction target state";

private static final String COMMENT_ERROR_MESSAGE = "Unexpected character in comment state";

private static final String BogusCommentState = "BogusComment";

private static void read(Tokeniser t, CharacterReader r) {
    switch (t.state) {
        case Data:
            readDataState(t, r, DATA_STATE_ERROR_MESSAGE);
            break;
        case DataWhitespace:
            readDataWhitespaceState(t, r, DATA_WHITESPACE_STATE_ERROR_MESSAGE);
            break;
        case CharacterReferenceInData:
            readCharacterReferenceInDataState(t, r, CHARACTER_REFERENCE_IN_DATA_ERROR_MESSAGE);
            break;
        case CharacterReferenceInRcdata:
            readCharacterReferenceInRcdataState(t, r, CHARACTER_REFERENCE_IN_RCDATA_ERROR_MESSAGE);
            break;
        case Rcdata:
            readRcdataState(t, r, CHARACTER_REFERENCE_IN_RCDATA_ERROR_MESSAGE);
            break;
        case Rawtext:
            readRawtextState(t, r);
            break;
        case PLAINTEXT:
            readPlaintextState(t, r);
            break;
        case TagOpen:
            readTagOpenState(t, r, TAG_OPEN_ERROR_MESSAGE);
            break;
        case TagName:
            readTagNameState(t, r, TAG_NAME_ERROR_MESSAGE);
            break;
        case RcdataLessthanSign:
            readRcdataLessthanSignState(t, r);
            break;
        case RCDATAEndTagOpen:
            readRCDATAEndTagOpenState(t, r);
            break;
        case RCDATAEndTagName:
            readRCDATAEndTagNameState(t, r);
            break;
        case RawtextLessthanSign:
            readRawtextLessthanSignState(t, r);
            break;
        case RawtextEndTagOpen:
            readRawtextEndTagOpenState(t, r);
            break;
        case RawtextEndTagName:
            readRawtextEndTagNameState(t, r);
            break;
        case ScriptDataLessthanSign:
            readScriptDataLessthanSignState(t, r);
            break;
        case ScriptDataEndTagOpen:
            readScriptDataEndTagOpenState(t, r);
            break;
        case ScriptDataEndTagName:
            readScriptDataEndTagNameState(t, r);
            break;
        case ScriptDataEscapeStart:
            readScriptDataEscapeStartState(t, r);
            break;
        case ScriptDataEscapeStartDash:
            readScriptDataEscapeStartDashState(t, r);
            break;
        case ScriptDataEscaped:
            readScriptDataEscapedState(t, r, SCRIPT_DATA_ESCAPED_ERROR_MESSAGE);
            break;
        case ScriptDataEscapedDash:
            readScriptDataEscapedDashState(t, r, SCRIPT_DATA_ESCAPED_ERROR_MESSAGE);
            break;
        case ScriptDataEscapedDashDash:
            readScriptDataEscapedDashDashState(t, r, SCRIPT_DATA_ESCAPED_ERROR_MESSAGE);
            break;
        case ScriptDataEscapedLessthanSign:
            readScriptDataEscapedLessthanSignState(t, r);
            break;
        case ScriptDataDoubleEscapeStart:
            readScriptDataDoubleEscapeStartState(t, r);
            break;
        case ScriptDataDoubleEscaped:
            readScriptDataDoubleEscapedState(t, r, SCRIPT_DATA_DOUBLE_ESCAPED_ERROR_MESSAGE);
            break;
        case ScriptDataDoubleEscapedDash:
            readScriptDataDoubleEscapedDashState(t, r, SCRIPT_DATA_DOUBLE_ESCAPED_ERROR_MESSAGE);
            break;
        case ScriptDataDoubleEscapedDashDash:
            readScriptDataDoubleEscapedDashDashState(t, r, SCRIPT_DATA_DOUBLE_ESCAPED_ERROR_MESSAGE);
            break;
        case ScriptDataDoubleEscapedLessthanSign:
            readScriptDataDoubleEscapedLessthanSignState(t, r);
            break;
        case BeforeAttributeName:
            readBeforeAttributeNameState(t, r, ATTRIBUTE_NAME_ERROR_MESSAGE);
            break;
        case AttributeName:
            readAttributeNameState(t, r, ATTRIBUTE_NAME_ERROR_MESSAGE);
            break;
        case AfterAttributeName:
            readAfterAttributeNameState(t, r, ATTRIBUTE_VALUE_ERROR_MESSAGE);
            break;
        case BeforeAttributeValue:
            readBeforeAttributeValueState(t, r, ATTRIBUTE_VALUE_ERROR_MESSAGE);
            break;
        case AttributeValue_doubleQuoted:
            readAttributeValue_doubleQuotedState(t, r, ATTRIBUTE_VALUE_ERROR_MESSAGE);
            break;
        case AttributeValue_singleQuoted:
            readAttributeValue_singleQuotedState(t, r, ATTRIBUTE_VALUE_ERROR_MESSAGE);
            break;
        case AttributeValue_unquoted:
            readAttributeValue_unquotedState(t, r, ATTRIBUTE_VALUE_ERROR_MESSAGE);
            break;
        case AfterAttributeValue_quoted:
            readAfterAttributeValue_quotedState(t, r, ATTRIBUTE_VALUE_ERROR_MESSAGE);
            break;
        case SelfClosingStartTag:
            readSelfClosingStartTagState(t, r);
            break;
        case BogusComment:
            readBogusCommentState(t, r);
            break;
        case MarkupDeclarationOpen:
            readMarkupDeclarationOpenState(t, r);
            break;
        case ProcessingInstructionOpen:
            readProcessingInstructionOpenState(t, r, PROCESSING_INSTRUCTION_ERROR_MESSAGE);
            break;
        case ProcessingInstructionTarget:
            readProcessingInstructionTargetState(t, r, PROCESSING_INSTRUCTION_TARGET_ERROR_MESSAGE);
            break;
        case ProcessingInstructionData:
            readProcessingInstructionDataState(t, r);
            break;
        case ProcessingInstructionQuestionable:
            readProcessingInstructionQuestionableState(t, r);
            break;
        case CommentStart:
            readCommentStartState(t, r);
            break;
        case CommentStartDash:
            readCommentStartDashState(t, r);
            break;
        case Comment:
            readCommentState(t, r);
            break;
        case CommentEndDash:
            readCommentEndDashState(t, r);
            break;
        case CommentEnd:
            readCommentEndState(t, r);
            break;
        case CommentEndBang:
            readCommentEndBangState(t, r);
            break;
        case Doctype:
            readDoctypeState(t, r);
            break;
        case BeforeDoctypeName:
            readBeforeDoctypeNameState(t, r);
            break;
        case DoctypeName:
            readDoctypeNameState(t, r);
            break;
        case AfterDoctypeName:
            readAfterDoctypeNameState(t, r);
            break;
        case BetweenDoctypePublicAndSystemIdentifiers:
            readBetweenDoctypePublicAndSystemIdentifiersState(t, r);
            break;
        case AfterDoctypePublicKeyword:
            readAfterDoctypePublicKeywordState(t, r);
            break;
        case BeforeDoctypePublicIdentifier:
            readBeforeDoctypePublicIdentifierState(t, r);
            break;
        case DoctypePublicIdentifier_doubleQuoted:
            readDoctypePublicIdentifier_doubleQuotedState(t, r);
            break;
        case DoctypePublicIdentifier_singleQuoted:
            readDoctypePublicIdentifier_singleQuotedState(t, r);
            break;
        case AfterDoctypePublicIdentifier:
            readAfterDoctypePublicIdentifierState(t, r);
            break;
        case AfterDoctypeSystemKeyword:
            readAfterDoctypeSystemKeywordState(t, r);
            break;
        case BeforeDoctypeSystemIdentifier:
            readBeforeDoctypeSystemIdentifierState(t, r);
            break;
        case DoctypeSystemIdentifier_doubleQuoted:
            readDoctypeSystemIdentifier_doubleQuotedState(t, r);
            break;
        case DoctypeSystemIdentifier_singleQuoted:
            readDoctypeSystemIdentifier_singleQuotedState(t, r);
            break;
        case AfterDoctypeSystemIdentifier:
            readAfterDoctypeSystemIdentifierState(t, r);
            break;
        case BogusDoctype:
            readBogusDoctypeState(t, r);
            break;
        case DoctypeInternalSubset:
            readDoctypeInternalSubsetState(t, r);
            break;
        case CdataSection:
            readCdataSectionState(t, r);
            break;
        default:
            throw new AssertionError("Unknown state: " + t.state);
    }
}

private static void readDataState(Tokeniser t, CharacterReader r, String errorMessage) {
    switch (r.current()) {
        case '&