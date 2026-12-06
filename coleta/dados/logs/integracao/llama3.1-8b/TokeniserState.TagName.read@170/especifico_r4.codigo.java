private static void read(Tokeniser t, CharacterReader r) {
    switch (this) {
        case Data:
            readData(t, r);
            break;
        case DataWhitespace:
            readDataWhitespace(t, r);
            break;
        case CharacterReferenceInData:
            readCharRefInData(t, r);
            break;
        case Rcdata:
            readRcdata(t, r);
            break;
        case CharacterReferenceInRcdata:
            readCharRefInRcdata(t, r);
            break;
        case Rawtext:
            readRawtext(t, r);
            break;
        case RawtextEndTagOpen:
            readRawtextEndTagOpen(t, r);
            break;
        case RawtextEndTagName:
            readRawtextEndTagName(t, r);
            break;
        case ScriptData:
            readScriptData(t, r);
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
        case DoctypeInternalSubset:
            readDoctypeInternalSubset(t, r);
            break;
        case BetweenDoctypePublicAndSystemIdentifiers:
            readBetweenDoctypePublicAndSystemIdentifiers(t, r);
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
    }
}

private static void readData(Tokeniser t, CharacterReader r) {
    // In data state, gather characters until a character reference or tag is found
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(this); // NOT replacement character (oddly?)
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

private static void readDataWhitespace(Tokeniser t, CharacterReader r) {
    // jsoup special: split batched Data characters where the spec handles them one by one.
    // After </script>, InHead puts the space in " -->" in the head and "-->" in the body.
    char c = r.current();
    if (StringUtil.isWhitespace(c)) {
        t.emit(r.consumeWhitespace());
    } else if (c == '&' && t.isWhitespaceReference()) {
        // whitespace references eg &#32; will extend this run; others will unread until after the whitespace token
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

private static void readCharRefInData(Tokeniser t, CharacterReader r) {
    // from & in data
    readCharRef(t, Data);
}

private static void readRcdata(Tokeniser t, CharacterReader r) {
    // Rcdata has text with character references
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

private static void readCharRefInRcdata(Tokeniser t, CharacterReader r) {
    // from & in rcdata
    readCharRef(t, Rcdata);
}

private static void readRawtext(Tokeniser t, CharacterReader r) {
    // from < in rcdata
    switch (r.current()) {
        case '<':
            t.advanceTransition(RawtextLessthanSign);
            break;
        case nullChar:
            t.error(this);
            t.emit(replacementChar);
            t.transition(Data);
            break;
        case eof:
            t.emit(new Token.EOF());
            break;
        default:
            String data = r.consumeRawData();
            t.emit(data);
            break;
    }
}

private static void readRawtextEndTagOpen(Tokeniser t, CharacterReader r) {
    // from < in rcdata
    switch (r.current()) {
        case '/':
            r.advance();
            t.transition(RawtextEndTagName);
            break;
        case '<':
            t.emit('<');
            t.transition(Rawtext);
            break;
        default:
            t.error(this);
            t.transition(Rawtext);
    }
}

private static void readRawtextEndTagName(Tokeniser t, CharacterReader r) {
    // from / in rcdata
    handleData