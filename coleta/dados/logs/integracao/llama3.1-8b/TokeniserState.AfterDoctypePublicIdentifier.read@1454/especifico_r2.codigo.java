// Extrair Função
private boolean isDataState(TokeniserState state) {
    return state == Data || state == DataWhitespace || state == CharacterReferenceInData || state == Rcdata;
}

private boolean isRcdataState(TokeniserState state) {
    return state == Rcdata || state == CharacterReferenceInRcdata;
}

private boolean isScriptDataState(TokeniserState state) {
    return state == ScriptData || state == CharacterReferenceInRcdata || state == ScriptDataEscapeStart || state == ScriptDataEscapeStartDash || state == ScriptDataEscaped || state == ScriptDataDoubleEscapeStart || state == ScriptDataDoubleEscaped;
}

private boolean isRawtextState(TokeniserState state) {
    return state == Rawtext || state == RawtextEndTagOpen || state == RawtextEndTagName;
}

private boolean isPlainTextState(TokeniserState state) {
    return state == PLAINTEXT;
}

private boolean isTagNameState(TokeniserState state) {
    return state == TagOpen || state == TagName || state == RcdataLessthanSign || state == RawtextLessthanSign || state == ScriptDataLessthanSign;
}

// Decompor Condicional
private void readDataState(Tokeniser t, CharacterReader r) {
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

private void readRcdataState(Tokeniser t, CharacterReader r) {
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

private void readScriptDataState(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInRcdata);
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

private void readRawtextState(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '<':
            t.advanceTransition(RawtextEndTagOpen);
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

private void readPlainTextState(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case nullChar:
            t.error(this);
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

private void readTagNameState(Tokeniser t, CharacterReader r) {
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
                t.error(this);
                t.emit('<'); // char that got us here
                t.transition(Data);
            }
            break;
    }
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
private void readDataState(Tokeniser t, CharacterReader r) {
    if (isDataState(t.state)) {
        readDataState(t, r);
    } else {
        t.error(this);
        t.transition(Data);
    }
}

private void readRcdataState(Tokeniser t, CharacterReader r) {
    if (isRcdataState(t.state)) {
        readRcdataState(t, r);
    } else {
        t.error(this);
        t.transition(Rcdata);
    }
}

private void readScriptDataState(Tokeniser t, CharacterReader r) {
    if (isScriptDataState(t.state)) {
        readScriptDataState(t, r);
    } else {
        t.error(this);
        t.transition(ScriptData);
    }
}

private void readRawtextState(Tokeniser t, CharacterReader r) {
    if (isRawtextState(t.state)) {
        readRawtextState(t, r);
    } else {
        t.error(this);
        t.transition(Rawtext);
    }
}

private void readPlainTextState(Tokeniser t, CharacterReader r) {
    if (isPlainTextState(t.state)) {
        readPlainTextState(t, r);
    } else {
        t.error(this);
        t.transition(PLAINTEXT);
    }
}

private void readTagNameState(Tokeniser t, CharacterReader r) {
    if (isTagNameState(t.state)) {
        readTagNameState(t, r);
    } else {
        t.error(this);
        t.transition(Data);
    }
}

// Refatoração final
@Override
void read(Tokeniser t, CharacterReader r) {
    switch (t.state) {
        case Data:
            readDataState(t, r);
            break;
        case DataWhitespace:
            readDataWhitespaceState(t, r);
            break;
        case Rcdata:
            readRcdataState(t, r);
            break;
        case CharacterReferenceInData:
            readCharacterReferenceInDataState(t, r);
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
            readTagNameState(t, r);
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
        case RawtextLessthanSign:
            readRawtextLessthanSignState(t, r);
            break;
        case ScriptDataLessthanSign:
            readScriptDataLessthanSignState(t, r);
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