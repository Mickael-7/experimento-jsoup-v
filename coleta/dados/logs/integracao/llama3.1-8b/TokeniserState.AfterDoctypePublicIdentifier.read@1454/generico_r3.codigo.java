// Método refatorado
void read(Tokeniser t, CharacterReader r) {
    switch (this) {
        case Data:
            dataStateRead(t, r);
            break;
        case DataWhitespace:
            dataWhitespaceStateRead(t, r);
            break;
        case CharacterReferenceInData:
            characterReferenceInDataStateRead(t, r);
            break;
        case Rcdata:
            rcdataStateRead(t, r);
            break;
        case CharacterReferenceInRcdata:
            characterReferenceInRcdataStateRead(t, r);
            break;
        case Rawtext:
            rawtextStateRead(t, r);
            break;
        case ScriptData:
            scriptDataStateRead(t, r);
            break;
        case PLAINTEXT:
            plaintextStateRead(t, r);
            break;
        case TagOpen:
            tagOpenStateRead(t, r);
            break;
        case EndTagOpen:
            endTagOpenStateRead(t, r);
            break;
        case TagName:
            tagNameStateRead(t, r);
            break;
        case RcdataLessthanSign:
            rcdataLessthanSignStateRead(t, r);
            break;
        case RCDATAEndTagOpen:
            rCDATAEndTagOpenStateRead(t, r);
            break;
        case RCDATAEndTagName:
            rCDATAEndTagNameStateRead(t, r);
            break;
        case RawtextLessthanSign:
            rawtextLessthanSignStateRead(t, r);
            break;
        case RawtextEndTagOpen:
            rawtextEndTagOpenStateRead(t, r);
            break;
        case RawtextEndTagName:
            rawtextEndTagNameStateRead(t, r);
            break;
        case ScriptDataLessthanSign:
            scriptDataLessthanSignStateRead(t, r);
            break;
        case ScriptDataEndTagOpen:
            scriptDataEndTagOpenStateRead(t, r);
            break;
        case ScriptDataEndTagName:
            scriptDataEndTagNameStateRead(t, r);
            break;
        case ScriptDataEscapeStart:
            scriptDataEscapeStartStateRead(t, r);
            break;
        case ScriptDataEscapeStartDash:
            scriptDataEscapeStartDashStateRead(t, r);
            break;
        case ScriptDataEscaped:
            scriptDataEscapedStateRead(t, r);
            break;
        case ScriptDataEscapedDash:
            scriptDataEscapedDashStateRead(t, r);
            break;
        case ScriptDataEscapedDashDash:
            scriptDataEscapedDashDashStateRead(t, r);
            break;
        case ScriptDataEscapedLessthanSign:
            scriptDataEscapedLessthanSignStateRead(t, r);
            break;
        case ScriptDataDoubleEscapeStart:
            scriptDataDoubleEscapeStartStateRead(t, r);
            break;
        case ScriptDataDoubleEscaped:
            scriptDataDoubleEscapedStateRead(t, r);
            break;
        case ScriptDataDoubleEscapedDash:
            scriptDataDoubleEscapedDashStateRead(t, r);
            break;
        case ScriptDataDoubleEscapedDashDash:
            scriptDataDoubleEscapedDashDashStateRead(t, r);
            break;
        case ScriptDataDoubleEscapedLessthanSign:
            scriptDataDoubleEscapedLessthanSignStateRead(t, r);
            break;
        case ScriptDataDoubleEscapeEnd:
            scriptDataDoubleEscapeEndStateRead(t, r);
            break;
        case BeforeAttributeName:
            beforeAttributeNameStateRead(t, r);
            break;
        case AttributeName:
            attributeNameStateRead(t, r);
            break;
        case AfterAttributeName:
            afterAttributeNameStateRead(t, r);
            break;
        case BeforeAttributeValue:
            beforeAttributeValueStateRead(t, r);
            break;
        case AttributeValue_doubleQuoted:
            attributeValue_doubleQuotedStateRead(t, r);
            break;
        case AttributeValue_singleQuoted:
            attributeValue_singleQuotedStateRead(t, r);
            break;
        case AttributeValue_unquoted:
            attributeValue_unquotedStateRead(t, r);
            break;
        case AfterAttributeValue_quoted:
            afterAttributeValue_quotedStateRead(t, r);
            break;
        case SelfClosingStartTag:
            selfClosingStartTagStateRead(t, r);
            break;
        case BogusComment:
            bogusCommentStateRead(t, r);
            break;
        case MarkupDeclarationOpen:
            markupDeclarationOpenStateRead(t, r);
            break;
        case ProcessingInstructionOpen:
            processingInstructionOpenStateRead(t, r);
            break;
        case ProcessingInstructionTarget:
            processingInstructionTargetStateRead(t, r);
            break;
        case AfterProcessingInstructionTarget:
            afterProcessingInstructionTargetStateRead(t, r);
            break;
        case ProcessingInstructionData:
            processingInstructionDataStateRead(t, r);
            break;
        case ProcessingInstructionQuestionable:
            processingInstructionQuestionableStateRead(t, r);
            break;
        case CommentStart:
            commentStartStateRead(t, r);
            break;
        case CommentStartDash:
            commentStartDashStateRead(t, r);
            break;
        case Comment:
            commentStateRead(t, r);
            break;
        case CommentEndDash:
            commentEndDashStateRead(t, r);
            break;
        case CommentEnd:
            commentEndStateRead(t, r);
            break;
        case CommentEndBang:
            commentEndBangStateRead(t, r);
            break;
        case Doctype:
            doctypeStateRead(t, r);
            break;
        case BeforeDoctypeName:
            beforeDoctypeNameStateRead(t, r);
            break;
        case DoctypeName:
            doctypeNameStateRead(t, r);
            break;
        case AfterDoctypeName:
            afterDoctypeNameStateRead(t, r);
            break;
        case BetweenDoctypePublicAndSystemIdentifiers:
            betweenDoctypePublicAndSystemIdentifiersStateRead(t, r);
            break;
        case AfterDoctypePublicKeyword:
            afterDoctypePublicKeywordStateRead(t, r);
            break;
        case BeforeDoctypePublicIdentifier:
            beforeDoctypePublicIdentifierStateRead(t, r);
            break;
        case DoctypePublicIdentifier_doubleQuoted:
            doctypePublicIdentifier_doubleQuotedStateRead(t, r);
            break;
        case DoctypePublicIdentifier_singleQuoted:
            doctypePublicIdentifier_singleQuotedStateRead(t, r);
            break;
        case AfterDoctypePublicIdentifier:
            afterDoctypePublicIdentifierStateRead(t, r);
            break;
        case AfterDoctypeSystemKeyword:
            afterDoctypeSystemKeywordStateRead(t, r);
            break;
        case BeforeDoctypeSystemIdentifier:
            beforeDoctypeSystemIdentifierStateRead(t, r);
            break;
        case DoctypeSystemIdentifier_doubleQuoted:
            doctypeSystemIdentifier_doubleQuotedStateRead(t, r);
            break;
        case DoctypeSystemIdentifier_singleQuoted:
            doctypeSystemIdentifier_singleQuotedStateRead(t, r);
            break;
        case AfterDoctypeSystemIdentifier:
            afterDoctypeSystemIdentifierStateRead(t, r);
            break;
        case BogusDoctype:
            bogusDoctypeStateRead(t, r);
            break;
        case DoctypeInternalSubset:
            doctypeInternalSubsetStateRead(t, r);
            break;
        case CdataSection:
            cdataSectionStateRead(t, r);
            break;
        default:
            throw new UnsupportedOperationException("Estado não suportado");
    }
}

// Métodos auxiliares
private void dataStateRead(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(this);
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

private void dataWhitespaceStateRead(Tokeniser t, CharacterReader r) {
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

private void characterReferenceInDataStateRead(Tokeniser t, CharacterReader r) {
    readCharRef(t, Data);
}

private void rcdataStateRead(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInRcdata);
            break;
        case '<':
            t.advanceTransition(RcdataLessthanSign);
            break;
        case nullChar:
            t.error(this);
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

private void characterReferenceInRcdataStateRead(Tokeniser t, CharacterReader r) {
    readCharRef(t, Rcdata);
}

private void rawtextStateRead(Tokeniser t, CharacterReader r) {
    readRawData(t, r, this, RawtextLessthanSign);
}

private void scriptDataStateRead(Tokeniser t, CharacterReader r) {
    readRawData(t, r, this, ScriptDataLessthanSign);
}

private void plaintextStateRead(Tokeniser t