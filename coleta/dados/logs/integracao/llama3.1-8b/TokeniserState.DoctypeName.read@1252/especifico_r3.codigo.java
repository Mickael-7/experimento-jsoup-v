// Extrair Função: extrai a lógica de leitura de dados em caracteres de uma função para uma função separada
private static void readCharacters(Tokeniser t, CharacterReader r) {
    String data = r.consumeData();
    t.emit(data);
}

// Extrair Função: extrai a lógica de leitura de dados em caracteres de uma função para uma função separada
private static void readWhitespaceCharacters(Tokeniser t, CharacterReader r) {
    if (StringUtil.isWhitespace(r.current())) {
        t.emit(r.consumeWhitespace());
    }
}

// Decompor Condicional: decomponha a lógica de decisão em diferentes condições
private static void readCharacterReference(Tokeniser t, CharacterReader r, TokeniserState advance) {
    int[] ref = t.consumeCharacterReference(null, false, false);
    if (ref != null) {
        t.emit(ref);
    } else {
        t.emit('&');
    }
    t.transition(advance);
}

// Decompor Condicional: decomponha a lógica de decisão em diferentes condições
private static void readCharRef(Tokeniser t, TokeniserState advance) {
    readCharacterReference(t, r, advance);
}

// Decompor Condicional: decomponha a lógica de decisão em diferentes condições
private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

// Decompor Condicional: decomponha a lógica de decisão em diferentes condições
private static void readDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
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
    t.transition(elseTransition);
}

// Decompor Condicional: decomponha a lógica de decisão em diferentes condições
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
            readCharacters(t, r);
            break;
    }
}

// Decompor Condicional: decomponha a lógica de decisão em diferentes condições
private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    // ...
}

// Substituir Condicional Aninhada por Cláusulas de Guarda: substitua as condições aninhadas por cláusulas de guarda
@Override
void read(Tokeniser t, CharacterReader r) {
    switch (this) {
        case Data:
            readData(t, r);
            break;
        case DataWhitespace:
            readWhitespaceData(t, r);
            break;
        case CharacterReferenceInData:
            readCharRef(t, r);
            break;
        case Rcdata:
            readRcdata(t, r);
            break;
        case CharacterReferenceInRcdata:
            readCharRef(t, r);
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
        case BetweenDoctypePublicAndSystemIdentifiers:
            readBetweenDoctypePublicAndSystemIdentifiers(t, r);
            break;
        case AfterDoctypePublicKeyword:
            readAfterDoctypePublicKeyword(t, r);