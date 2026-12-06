// Extrair Função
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

// Decompor Condicional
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

// Substituir Condicional Aninhada por Cláusulas de Guarda
private static boolean isProcessingInstructionWhitespace(Tokeniser tokeniser, char c) {
    return c == '\t' || c == '\n' || c == '\r' || c == ' ' || tokeniser.syntax != xml && c == '\f';
}

private static boolean isHtmlProcessingInstructionTarget(char c) {
    return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' || c == '_';
}

private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
    byte context = None;
    TokenData subset = t.doctypePending.internalSubset;

    while (true) {
        char c = r.consume();
        switch (c) {
            case '\'':
                subset.append(c);
                if (context == None) context = SingleQuote;
                else if (context == SingleQuote) context = None;
                break;
            case '"':
                subset.append(c);
                if (context == None) context = DoubleQuote;
                else if (context == DoubleQuote) context = None;
                break;
            case '<':
                subset.append(c);
                if (context == None) {
                    if (r.matchConsume("!--")) {
                        subset.append("!--");
                        context = Comment;
                    } else if (r.matchConsume("?")) {
                        subset.append('?');
                        context = ProcessingInstruction;
                    }
                }
                break;
            case '-':
                subset.append(c);
                if (context == Comment && r.matchConsume("->")) {
                    subset.append("->");
                    context = None;
                }
                break;
            case '?':
                subset.append(c);
                if (context == ProcessingInstruction && r.matches('>')) {
                    r.advance();
                    subset.append('>');
                    context = None;
                }
                break;
            case ']':
                if (context == None) {
                    String ws = r.consumeMatching(StringUtil::isWhitespace);
                    if (r.matches('>')) {
                        r.advance();
                        t.emitDoctypePending();
                        t.transition(Data);
                        return;
                    }
                    subset.append(c);
                    subset.append(ws);
                    break;
                }
                subset.append(c);
                break;
            case nullChar:
                t.error(current);
                subset.append(replacementChar);
                break;
            case eof:
                t.eofError(current);
                t.emitDoctypePending();
                t.transition(Data);
                return;
            default:
                subset.append(c);
                break;
        }
    }
}

// Refatoração do método read
@Override
void read(Tokeniser t, CharacterReader r) {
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
            readRawData(t, r, this, RawtextLessthanSign);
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
            handleDataEndTag(t, r, RCDATAEndTagOpen);
            break;
        case RawtextLessthanSign:
            readRawtextLessthanSign(t, r);
            break;
        case RawtextEndTagOpen:
            readRawtextEndTagOpen(t, r);
            break;
        case RawtextEndTagName:
            handleDataEndTag(t, r, RawtextEndTagOpen);
            break;
        case ScriptDataLessthanSign:
            readScriptDataLessthanSign(t, r);
            break;
        case ScriptDataEndTagOpen:
            readScriptDataEndTagOpen(t, r);
            break;
        case ScriptDataEndTagName:
            handleDataEndTag(t, r, ScriptDataEndTagOpen);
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
            readAttributeValueDoubleQuoted(t, r);
            break;
        case AttributeValue_singleQuoted:
            readAttributeValueSingleQuoted(t, r);
            break;
        case AttributeValue_unquoted:
            readAttributeValueUnquoted(t, r);
            break;
        case AfterAttributeValue_quoted:
            readAfterAttributeValueQuoted(t, r);
            break;
        case SelfClosingStartTag:
            readSelfClosingStartTag(t, r);
            break;
        case BogusComment: