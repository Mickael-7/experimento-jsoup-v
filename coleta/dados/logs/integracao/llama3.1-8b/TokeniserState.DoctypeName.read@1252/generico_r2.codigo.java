// Novos métodos

private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return;
    }

    if (!r.isEmpty()) {
        char c = r.current();
        if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
            r.advance();
            t.tagPending.appendTagName(c);
            return;
        }
    }

    if (t.isAppropriateEndTagToken() && !r.isEmpty()) {
        switch (r.current()) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                r.advance();
                t.transition(BeforeAttributeName);
                return;
            case '/':
                r.advance();
                t.transition(SelfClosingStartTag);
                return;
            case '>':
                r.advance();
                t.emitTagPending();
                t.transition(Data);
                return;
        }
    }

    t.emit("</");
    t.emit(t.tagPending.name());
    t.transition(elseTransition); // reconsume the current character in the text state
}

private static boolean isCustomEndTagNameChar(char c) {
    return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
}

private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    switch (r.current()) {
        case '<':
            t.advanceTransition(advance);
            break;
        case nullChar:
            t.error(current);
            r.advance();
            t.emit(replacementChar);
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

private static void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
}

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.dataBuffer.append(Normalizer.asciiLowerCase(name));
        t.emit(name);
        return;
    }

    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
        case '/':
        case '>':
            if (t.dataBuffer.value().equals("script"))
                t.transition(primary);
            else
                t.transition(fallback);
            t.emit(c);
            break;
        default:
            r.unconsume();
            t.transition(fallback);
    }
}

// Método refatorado
@Override
void read(Tokeniser t, CharacterReader r) {
    switch (this) {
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
            readRcdataState(t, r);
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
            readAttributeValueDoubleQuotedState(t, r);
            break;
        case AttributeValue_singleQuoted:
            readAttributeValueSingleQuotedState(t, r);
            break;
        case AttributeValue_unquoted:
            readAttributeValueUnquotedState(t, r);
            break;
        case AfterAttributeValue_quoted:
            readAfterAttributeValueQuotedState(t, r);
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
            readDoctypePublicIdentifierDoubleQuotedState(t, r);
            break;
        case DoctypePublicIdentifier_singleQuoted:
            readDoctypePublicIdentifierSingleQuotedState(t, r);
            break;