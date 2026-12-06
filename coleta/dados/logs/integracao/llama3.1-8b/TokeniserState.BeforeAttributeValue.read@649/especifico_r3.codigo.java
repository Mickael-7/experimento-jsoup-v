private static void read(Tokeniser t, CharacterReader r) {
    switch (this) {
        case Data:
            readData(t, r);
            break;
        case DataWhitespace:
            readDataWhitespace(t, r);
            break;
        case CharacterReferenceInData:
            readCharRef(t, Data);
            break;
        case Rcdata:
            readRcdata(t, r);
            break;
        case CharacterReferenceInRcdata:
            readCharRef(t, Rcdata);
            break;
        case Rawtext:
            readRawText(t, r);
            break;
        case ScriptData:
            readScriptData(t, r);
            break;
        case PLAINTEXT:
            readPlainText(t, r);
            break;
        case TagOpen:
            readTagOpen(t, r);
            break;
        case EndTagOpen:
            readEndTagOpen(t, r);
            break;
        case TagName:
            readTagName(t, r);
            break;
        case RcdataLessthanSign:
            readRcdataLessthanSign(t, r);
            break;
        case RCDATAEndTagOpen:
            readRCDATAEndTagOpen(t, r);
            break;
        case RCDATAEndTagName:
            readRCDATAEndTagName(t, r);
            break;
        case RawtextLessthanSign:
            readRawtextLessthanSign(t, r);
            break;
        case RawtextEndTagOpen:
            readRawtextEndTagOpen(t, r);
            break;
        case RawtextEndTagName:
            readRawtextEndTagName(t, r);
            break;
        case ScriptDataLessthanSign:
            readScriptDataLessthanSign(t, r);
            break;
        case ScriptDataEndTagOpen:
            readScriptDataEndTagOpen(t, r);
            break;
        case ScriptDataEndTagName:
            readScriptDataEndTagName(t, r);
            break;
        case ScriptDataEscapeStart:
            readScriptDataEscapeStart(t, r);
            break;
        case ScriptDataEscapeStartDash:
            readScriptDataEscapeStartDash(t, r);
            break;
        case ScriptDataEscaped:
            readScriptDataEscaped(t, r);
            break;
        case ScriptDataEscapedDash:
            readScriptDataEscapedDash(t, r);
            break;
        case ScriptDataEscapedDashDash:
            readScriptDataEscapedDashDash(t, r);
            break;
        case ScriptDataEscapedLessthanSign:
            readScriptDataEscapedLessthanSign(t, r);
            break;
        case ScriptDataDoubleEscapeStart:
            readScriptDataDoubleEscapeStart(t, r);
            break;
        case ScriptDataDoubleEscaped:
            readScriptDataDoubleEscaped(t, r);
            break;
        case ScriptDataDoubleEscapedDash:
            readScriptDataDoubleEscapedDash(t, r);
            break;
        case ScriptDataDoubleEscapedDashDash:
            readScriptDataDoubleEscapedDashDash(t, r);
            break;
        case ScriptDataDoubleEscapedLessthanSign:
            readScriptDataDoubleEscapedLessthanSign(t, r);
            break;
        case ScriptDataDoubleEscapeEnd:
            readScriptDataDoubleEscapeEnd(t, r);
            break;
        case BeforeAttributeName:
            readBeforeAttributeName(t, r);
            break;
        case AttributeName:
            readAttributeName(t, r);
            break;
        case AfterAttributeName:
            readAfterAttributeName(t, r);
            break;
        case BeforeAttributeValue:
            readBeforeAttributeValue(t, r);
            break;
        case AttributeValue_doubleQuoted:
            readAttributeValue_doubleQuoted(t, r);
            break;
        case AttributeValue_singleQuoted:
            readAttributeValue_singleQuoted(t, r);
            break;
        case AttributeValue_unquoted:
            readAttributeValue_unquoted(t, r);
            break;
        case AfterAttributeValue_quoted:
            readAfterAttributeValue_quoted(t, r);
            break;
        case SelfClosingStartTag:
            readSelfClosingStartTag(t, r);
            break;
        case BogusComment:
            readBogusComment(t, r);
            break;
        case MarkupDeclarationOpen:
            readMarkupDeclarationOpen(t, r);
            break;
        case ProcessingInstructionOpen:
            readProcessingInstructionOpen(t, r);
            break;
        case ProcessingInstructionTarget:
            readProcessingInstructionTarget(t, r);
            break;
        case AfterProcessingInstructionTarget:
            readAfterProcessingInstructionTarget(t, r);
            break;
        case ProcessingInstructionData:
            readProcessingInstructionData(t, r);
            break;
        case ProcessingInstructionQuestionable:
            readProcessingInstructionQuestionable(t, r);
            break;
        case CommentStart:
            readCommentStart(t, r);
            break;
        case CommentStartDash:
            readCommentStartDash(t, r);
            break;
        case Comment:
            readComment(t, r);
            break;
        case CommentEndDash:
            readCommentEndDash(t, r);
            break;
        case CommentEnd:
            readCommentEnd(t, r);
            break;
        case CommentEndBang:
            readCommentEndBang(t, r);
            break;
        case Doctype:
            readDoctype(t, r);
            break;
        case BeforeDoctypeName:
            readBeforeDoctypeName(t, r);
            break;
        case DoctypeName:
            readDoctypeName(t, r);
            break;
        case AfterDoctypeName:
            readAfterDoctypeName(t, r);
            break;
        case AfterDoctypePublicKeyword:
            readAfterDoctypePublicKeyword(t, r);
            break;
        case BeforeDoctypePublicIdentifier:
            readBeforeDoctypePublicIdentifier(t, r);
            break;
        case DoctypePublicIdentifier_doubleQuoted:
            readDoctypePublicIdentifier_doubleQuoted(t, r);
            break;
        case DoctypePublicIdentifier_singleQuoted:
            readDoctypePublicIdentifier_singleQuoted(t, r);
            break;
        case AfterDoctypePublicIdentifier:
            readAfterDoctypePublicIdentifier(t, r);
            break;
        case BetweenDoctypePublicAndSystemIdentifiers:
            readBetweenDoctypePublicAndSystemIdentifiers(t, r);
            break;
        case AfterDoctypeSystemKeyword:
            readAfterDoctypeSystemKeyword(t, r);
            break;
        case BeforeDoctypeSystemIdentifier:
            readBeforeDoctypeSystemIdentifier(t, r);
            break;
        case DoctypeSystemIdentifier_doubleQuoted:
            readDoctypeSystemIdentifier_doubleQuoted(t, r);
            break;
        case DoctypeSystemIdentifier_singleQuoted:
            readDoctypeSystemIdentifier_singleQuoted(t, r);
            break;
        case AfterDoctypeSystemIdentifier:
            readAfterDoctypeSystemIdentifier(t, r);
            break;
        case BogusDoctype:
            readBogusDoctype(t, r);
            break;
        case DoctypeInternalSubset:
            readDoctypeInternalSubset(t, r);
            break;
        case CdataSection:
            readCdataSection(t, r);
            break;
    }
}

private void readData(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(this);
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

private void readDataWhitespace(Tokeniser t, CharacterReader r) {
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
        // splitting before a null could leave a stray space before a later frameset
        if (c != nullChar && t.charPending.data.hasData()) t.emitCharacters();
    }
}

private void readRcdata(Tokeniser t, CharacterReader r) {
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

private void readScriptData(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(ScriptDataLessthanSign);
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

private void readRawText(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '<':
            t.advanceTransition(RawtextLessthanSign);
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
            String data = r.consumeRawData();
            t.emit