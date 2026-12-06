// refatoração do método read
enum TokeniserState {
    // ...

    @Override
    void read(Tokeniser t, CharacterReader r) {
        switch (t.state) {
            case CharacterReferenceInData:
                readCharRef(t, Data);
                break;
            case CharacterReferenceInRcdata:
                readCharRef(t, Rcdata);
                break;
            case CharacterReferenceInAttributeValue:
                readCharRef(t, AttributeValue);
                break;
            case Rawtext:
                readRawData(t, r, this, RawtextLessthanSign);
                break;
            case ScriptData:
                readRawData(t, r, this, ScriptDataLessthanSign);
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
            case RawtextLessthanSign:
                readRawtextLessthanSign(t, r);
                break;
            case ScriptDataLessthanSign:
                readScriptDataLessthanSign(t, r);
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
            case DoctypeInternalSubset:
                readDoctypeInternalSubset(t, r, this);
                break;
            case CdataSection:
                readCdataSection(t, r);
                break;
            default:
                throw new AssertionError("Invalid state: " + t.state);
        }
    }

    // métodos auxiliares para cada estado
    private void readCharRef(Tokeniser t, TokeniserState nextState) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(nextState);
    }

    private void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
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

    private void readPlainText(Tokeniser t, CharacterReader r) {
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

    private void readTagOpen(Tokeniser t, CharacterReader r) {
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
                    t.emit('<'); // char que nos levou aqui
                    t.transition(Data);
                }
                break;
        }
    }

    private void readEndTagOpen(Tokeniser t, CharacterReader r) {
        if (r.isEmpty()) {
            t.eofError(this);
            t.emit("</");
            t.transition(Data);
        } else if (r.matchesAsciiAlpha()) {
            t.createTagPending(false);
            t.transition(TagName);
        } else if (r.matches('>')) {
            t.error(this);
            t.advanceTransition(Data);
        } else {
            t.error(this);
            t.createBogusCommentPending();
            t.transition(BogusComment);
        }
    }

    private void readTagName(Tokeniser t, CharacterReader r) {
        String tagName = r.consumeTagName();
        t.tagPending.appendTagName(tagName);

        char c = r.consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                t.transition(BeforeAttributeName);
                break;
            case '/':
                t.transition(SelfClosingStartTag);
                break;
            case '>':
                t.emitTagPending();
                t.transition(Data);
                break;
            case nullChar: // caractere de substituição
                t.tagPending.appendTagName(replacementStr);
                break;
            case eof: // caractere de fim do arquivo
                t.eofError(this);
                t.transition