private static void read(Tokeniser t, CharacterReader r) {
    switch (t.currentState) {
        case Data:
            dataState(t, r);
            break;
        case DataWhitespace:
            dataWhitespaceState(t, r);
            break;
        case CharacterReferenceInData:
            characterReferenceInDataState(t, r);
            break;
        case Rcdata:
            rcdataState(t, r);
            break;
        case CharacterReferenceInRcdata:
            characterReferenceInRcdataState(t, r);
            break;
        case Rawtext:
            rawtextState(t, r);
            break;
        case ScriptData:
            scriptDataState(t, r);
            break;
        case PLAINTEXT:
            plaintextState(t, r);
            break;
        case TagOpen:
            tagOpenState(t, r);
            break;
        case EndTagOpen:
            endTagOpenState(t, r);
            break;
        case TagName:
            tagNameState(t, r);
            break;
        case RcdataLessthanSign:
            rcdataLessthanSignState(t, r);
            break;
        case RawtextLessthanSign:
            rawtextLessthanSignState(t, r);
            break;
        case ScriptDataLessthanSign:
            scriptDataLessthanSignState(t, r);
            break;
        case ScriptDataEscapeStart:
            scriptDataEscapeStartState(t, r);
            break;
        case ScriptDataEscapeStartDash:
            scriptDataEscapeStartDashState(t, r);
            break;
        case ScriptDataEscaped:
            scriptDataEscapedState(t, r);
            break;
        case ScriptDataEscapedDash:
            scriptDataEscapedDashState(t, r);
            break;
        case ScriptDataEscapedDashDash:
            scriptDataEscapedDashDashState(t, r);
            break;
        case ScriptDataEscapedLessthanSign:
            scriptDataEscapedLessthanSignState(t, r);
            break;
        case ScriptDataDoubleEscapeStart:
            scriptDataDoubleEscapeStartState(t, r);
            break;
        case ScriptDataDoubleEscaped:
            scriptDataDoubleEscapedState(t, r);
            break;
        case ScriptDataDoubleEscapedDash:
            scriptDataDoubleEscapedDashState(t, r);
            break;
        case ScriptDataDoubleEscapedDashDash:
            scriptDataDoubleEscapedDashDashState(t, r);
            break;
        case ScriptDataDoubleEscapedLessthanSign:
            scriptDataDoubleEscapedLessthanSignState(t, r);
            break;
        case ScriptDataDoubleEscapeEnd:
            scriptDataDoubleEscapeEndState(t, r);
            break;
        case BeforeAttributeName:
            beforeAttributeNameState(t, r);
            break;
        case AttributeName:
            attributeNameState(t, r);
            break;
        case AfterAttributeName:
            afterAttributeNameState(t, r);
            break;
        case BeforeAttributeValue:
            beforeAttributeValueState(t, r);
            break;
        case AttributeValue_doubleQuoted:
            attributeValueDoubleQuotedState(t, r);
            break;
        case AttributeValue_singleQuoted:
            attributeValueSingleQuotedState(t, r);
            break;
        case AttributeValue_unquoted:
            attributeValueUnquotedState(t, r);
            break;
        case AfterAttributeValue_quoted:
            afterAttributeValueQuotedState(t, r);
            break;
        case SelfClosingStartTag:
            selfClosingStartTagState(t, r);
            break;
        case BogusComment:
            bogusCommentState(t, r);
            break;
        case MarkupDeclarationOpen:
            markupDeclarationOpenState(t, r);
            break;
        case ProcessingInstructionOpen:
            processingInstructionOpenState(t, r);
            break;
        case ProcessingInstructionTarget:
            processingInstructionTargetState(t, r);
            break;
        case AfterProcessingInstructionTarget:
            afterProcessingInstructionTargetState(t, r);
            break;
        case ProcessingInstructionData:
            processingInstructionDataState(t, r);
            break;
        case ProcessingInstructionQuestionable:
            processingInstructionQuestionableState(t, r);
            break;
        case CommentStart:
            commentStartState(t, r);
            break;
        case CommentStartDash:
            commentStartDashState(t, r);
            break;
        case Comment:
            commentState(t, r);
            break;
        case CommentEndDash:
            commentEndDashState(t, r);
            break;
        case CommentEnd:
            commentEndState(t, r);
            break;
        case CommentEndBang:
            commentEndBangState(t, r);
            break;
        case Doctype:
            doctypeState(t, r);
            break;
        case BeforeDoctypeName:
            beforeDoctypeNameState(t, r);
            break;
        case DoctypeName:
            doctypeNameState(t, r);
            break;
        case AfterDoctypeName:
            afterDoctypeNameState(t, r);
            break;
        case BetweenDoctypePublicAndSystemIdentifiers:
            betweenDoctypePublicAndSystemIdentifiersState(t, r);
            break;
        case AfterDoctypePublicKeyword:
            afterDoctypePublicKeywordState(t, r);
            break;
        case BeforeDoctypePublicIdentifier:
            beforeDoctypePublicIdentifierState(t, r);
            break;
        case DoctypePublicIdentifier_doubleQuoted:
            doctypePublicIdentifierDoubleQuotedState(t, r);
            break;
        case DoctypePublicIdentifier_singleQuoted:
            doctypePublicIdentifierSingleQuotedState(t, r);
            break;
        case AfterDoctypePublicIdentifier:
            afterDoctypePublicIdentifierState(t, r);
            break;
        case AfterDoctypeSystemKeyword:
            afterDoctypeSystemKeywordState(t, r);
            break;
        case BeforeDoctypeSystemIdentifier:
            beforeDoctypeSystemIdentifierState(t, r);
            break;
        case DoctypeSystemIdentifier_doubleQuoted:
            doctypeSystemIdentifierDoubleQuotedState(t, r);
            break;
        case DoctypeSystemIdentifier_singleQuoted:
            doctypeSystemIdentifierSingleQuotedState(t, r);
            break;
        case AfterDoctypeSystemIdentifier:
            afterDoctypeSystemIdentifierState(t, r);
            break;
        case BogusDoctype:
            bogusDoctypeState(t, r);
            break;
        case DoctypeInternalSubset:
            doctypeInternalSubsetState(t, r);
            break;
        case CdataSection:
            cdataSectionState(t, r);
            break;
    }
}

private static void dataState(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(Data);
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

private static void dataWhitespaceState(Tokeniser t, CharacterReader r) {
    char c = r.current();
    if (StringUtil.isWhitespace(c)) {
        t.emit(r.consumeWhitespace());
    } else if (c == '&' && t.isWhitespaceReference()) {
        r.advance();
        int[] ref = t.consumeCharacterReference(null, false, false);
        assert ref != null;
        t.emit(ref);
    } else {
        t.transition(Data);
        if (c != nullChar && t.charPending.data.hasData()) t.emitCharacters();
    }
}

private static void characterReferenceInDataState(Tokeniser t, CharacterReader r) {
    readCharRef(t, Data);
}

private static void rcdataState(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInRcdata);
            break;
        case '<':
            t.advanceTransition(RcdataLessthanSign);
            break;
        case nullChar:
            t.error(Rcdata);
            r.advance();
            t.emit(replacementChar);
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

private static void characterReferenceInRcdataState(Tokeniser t, CharacterReader r) {
    readCharRef(t, Rcdata);
}

private static void rawtextState(Tokeniser t, CharacterReader r) {
    readRawData(t, r, Rawtext, RawtextLessthanSign);
}

private static void scriptDataState(Tokeniser t, CharacterReader r) {
    readRawData(t, r, ScriptData, ScriptDataLessthanSign);
}

private static void plaintextState(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case nullChar:
            t.error(PLAINTEXT);
            r.advance();
            t.emit(replacementChar);
            break;
        case eof:
            t.emit(new Token.EOF());
            break;
        default:
            String data = r.consumeTo(nullChar);
            t.emit(data);
            break;
    }
}

private static void tagOpenState(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '!':
            t.advanceTransition(MarkupDeclarationOpen);
            break;
        case '/':
            t.advanceTransition(EndTagOpen);
            break;
        case '?':
            t.advanceTransition(ProcessingInstructionOpen);
            break;
        default:
            if (r.matchesAsciiAlpha()) {
                t.createTagPending(true);
                t.transition(TagName);
            } else {
                t.error(TagOpen);
                t.emit('<'); // char that got us here
                t.transition(Data);
            }
    }
}

private static void endTagOpenState(Tokeniser t, CharacterReader