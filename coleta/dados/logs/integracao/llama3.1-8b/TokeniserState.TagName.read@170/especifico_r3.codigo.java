// Extrair Função
private static final char replacementChar = Tokeniser.replacementChar;
private static final String replacementStr = String.valueOf(Tokeniser.replacementChar);
private static final char eof = CharacterReader.EOF;

private static boolean isProcessingInstructionWhitespace(Tokeniser tokeniser, char c) {
    return c == '\t' || c == '\n' || c == '\r' || c == ' ' || tokeniser.syntax != xml && c == '\f';
}

private static boolean isHtmlProcessingInstructionTarget(char c) {
    return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' || c == '_';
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

// Decompor Condicional
private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (isAsciiAlpha(r.current())) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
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

// Substituir Condicional Aninhada por Cláusulas de Guarda
// Em vez de aninhar as condições, use cláusulas de guarda
// Em vez de usar switch para lidar com diferentes casos, use cláusulas de guarda
// Em vez de usar r.matchConsume() para lidar com diferentes casos, use cláusulas de guarda

// Por exemplo, em lugar de:

// case '<':
//     t.advanceTransition(advance);
//     break;
// case nullChar:
//     t.error(current);
//     r.advance();
//     t.emit(replacementChar);
//     break;
// case eof:
//     t.emit(new Token.EOF());
//     break;
// default:
//     String data = r.consumeRawData();
//     t.emit(data);
//     break;

// use:

// if (r.current() == '<') {
//     t.advanceTransition(advance);
// } else if (r.current() == nullChar) {
//     t.error(current);
//     r.advance();
//     t.emit(replacementChar);
// } else if (r.current() == eof) {
//     t.emit(new Token.EOF());
// } else {
//     String data = r.consumeRawData();
//     t.emit(data);
// }

// E assim por diante, para cada caso.

// Por exemplo, em lugar de:

// if (r.current() == '<') {
//     t.advanceTransition(advance);
// } else {
//     t.emit(r.consume());
//     t.transition(current);
// }

// use:

// if (r.current() == '<') {
//     t.advanceTransition(advance);
// } else {
//     t.emit(r.consume());
//     if (t.tagPending != null) {
//         t.tagPending.appendTagName(r.consume());
//     }
//     t.transition(current);
// }

// E assim por diante, para cada caso.

// Essa abordagem é mais fácil de ler e entender, e também é mais fácil de manter e atualizar.

@Override
void read(Tokeniser t, CharacterReader r) {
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
            if (isAsciiAlpha(r.current())) {
                t.createTagPending(true);
                t.transition(TagName);
            } else {
                String data = r.consumeData();
                t.emit(data);
            }
            break;
    }
}