private static void read(Tokeniser t, CharacterReader r) {
    switch (t.state) {
        case Data:
            readDataState(t, r);
            break;
        case DataWhitespace:
            readDataWhitespaceState(t, r);
            break;
        case CharacterReferenceInData:
            readCharRef(t, Data);
            break;
        case Rcdata:
            readRcdataType(t, r);
            break;
        case CharacterReferenceInRcdata:
            readCharRef(t, Rcdata);
            break;
        case Rawtext:
            readRawtextState(t, r);
            break;
        case ScriptData:
            readScriptDataState(t, r);
            break;
        case PLAINTEXT:
            readPlainTextState(t, r);
            break;
        case TagOpen:
            readTagOpenState(t, r);
            break;
        case EndTagOpen:
            readEndTagOpenState(t, r);
            break;
        case TagName:
            readTagNameState(t, r);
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
            readScriptDataEscapedState(t, r);
            break;
        case ScriptDataEscapedDash:
            readScriptDataEscapedDashState(t, r);
            break;
        case ScriptDataEscapedDashDash:
            readScriptDataEscapedDashDashState(t, r);
            break;
        case ScriptDataEscapedLessthanSign:
            readScriptDataEscapedLessthanSignState(t, r);
            break;
        case ScriptDataDoubleEscapeStart:
            readScriptDataDoubleEscapeStartState(t, r);
            break;
        case ScriptDataDoubleEscaped:
            readScriptDataDoubleEscapedState(t, r);
            break;
        case ScriptDataDoubleEscapedDash:
            readScriptDataDoubleEscapedDashState(t, r);
            break;
        case ScriptDataDoubleEscapedDashDash:
            readScriptDataDoubleEscapedDashDashState(t, r);
            break;
        case ScriptDataDoubleEscapedLessthanSign:
            readScriptDataDoubleEscapedLessthanSignState(t, r);
            break;
        case BeforeAttributeName:
            readBeforeAttributeNameState(t, r);
            break;
        case AttributeName:
            readAttributeNameState(t, r);
            break;
        case AfterAttributeName:
            readAfterAttributeNameState(t, r);
            break;
        case BeforeAttributeValue:
            readBeforeAttributeValueState(t, r);
            break;
        case AttributeValue_doubleQuoted:
            readAttributeValue_doubleQuotedState(t, r);
            break;
        case AttributeValue_singleQuoted:
            readAttributeValue_singleQuotedState(t, r);
            break;
        case AttributeValue_unquoted:
            readAttributeValue_unquotedState(t, r);
            break;
        case AfterAttributeValue_quoted:
            readAfterAttributeValue_quotedState(t, r);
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
            readProcessingInstructionOpenState(t, r);
            break;
        case ProcessingInstructionTarget:
            readProcessingInstructionTargetState(t, r);
            break;
        case AfterProcessingInstructionTarget:
            readAfterProcessingInstructionTargetState(t, r);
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

private static void readDataState(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(Data);
            r.advance();
            t.emit(r.consume());
            break;
        case eof:
            t.emit(new Token.EOF());
            break;
        default:
            String data = r.consumeData();
            t.emit(data);
            break;
    }
}

// ... rest of the states ...

private static void readDoctypeState(Tokeniser t, CharacterReader r) {
    if (r.matchesAsciiAlpha()) {
        t.createDoctypePending();
        t.transition(BeforeDoctypeName);
        return;
    }
    char c = r.current();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            r.advance();
            break;
        case nullChar:
            t.error(Doctype);
            t.createDoctypePending();
            t.doctypePending.name.append(replacementChar);
            t.advanceTransition(BeforeDoctypeName);
            break;
        case '>':
            t.error(Doctype);
            t.createDoctypePending();
            t.doctypePending.forceQuirks = true;
            r.advance();
            t.emitDoctypePending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(Doctype);
            t.createDoctypePending();
            t.doctypePending.forceQuirks = true;
            t.emitDoctypePending();
            t.transition(Data);
            break;
        default:
            t.createDoctypePending();
            t.doctypePending.name.append(c);
            t.advanceTransition(BeforeDoctypeName);
    }
}

// ... rest of the states ...

private static void readDoctypeInternalSubsetState(Tokeniser t, CharacterReader r) {
    final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
    byte context = None;
    TokenData subset = t.doctypePending.internalSubset;

    while (true) {
        char c = r.consume();
        switch (c) {
            case '\'':
                subset.append(c);
                if (context == None) context = SingleQuote;
                else if (context == SingleQuote) context =