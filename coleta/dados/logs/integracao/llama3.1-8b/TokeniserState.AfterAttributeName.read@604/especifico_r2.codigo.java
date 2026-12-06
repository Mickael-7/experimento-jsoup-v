// Extrair Função
private static void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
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

// Decompor Condicional
private static boolean isProcessingInstructionWhitespace(Tokeniser tokeniser, char c) {
    return c == '\t' || c == '\n' || c == '\r' || c == ' ' || tokeniser.syntax != xml && c == '\f';
}

private static boolean isHtmlProcessingInstructionTarget(char c) {
    return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' || c == '_';
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    byte context = 0;
    TokenData subset = t.doctypePending.internalSubset;

    while (true) {
        char c = r.consume();
        switch (c) {
            case '\'':
                if (context == 0) {
                    subset.append(c);
                    context = 1;
                } else if (context == 1) {
                    subset.append(c);
                    context = 0;
                } else {
                    t.error(current);
                }
                break;
            case '"':
                if (context == 0) {
                    subset.append(c);
                    context = 2;
                } else if (context == 2) {
                    subset.append(c);
                    context = 0;
                } else {
                    t.error(current);
                }
                break;
            case '<':
                if (context == 0) {
                    subset.append(c);
                    if (r.matchConsume("!--")) {
                        subset.append("!--");
                        context = 3;
                    } else if (r.matchConsume("?")) {
                        subset.append('?');
                        context = 4;
                    }
                } else if (context == 3) {
                    if (r.matchConsume("->")) {
                        subset.append("->");
                        context = 0;
                    } else {
                        t.error(current);
                    }
                }
                break;
            case '-':
                if (context == 3) {
                    if (r.matchConsume("->")) {
                        subset.append("->");
                        context = 0;
                    } else {
                        subset.append(c);
                    }
                } else {
                    subset.append(c);
                }
                break;
            case '?':
                if (context == 4) {
                    if (r.matches('>')) {
                        r.advance();
                        subset.append('>');
                        context = 0;
                    } else {
                        subset.append(c);
                    }
                } else {
                    subset.append(c);
                }
                break;
            case ']':
                if (context == 0) {
                    String ws = r.consumeMatching(StringUtil::isWhitespace);
                    if (r.matches('>')) {
                        r.advance();
                        t.emitDoctypePending();
                        t.transition(Data);
                        return;
                    }
                    subset.append(c);
                    subset.append(ws);
                } else {
                    subset.append(c);
                }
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

// Novos métodos
private static void readCommentStartDash(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.current();
    switch (c) {
        case '-':
            r.advance();
            t.transition(CommentEndDash);
            break;
        case '>':
            t.error(this);
            r.advance();
            t.emitCommentPending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append('-');
            t.transition(Comment);
    }
}

private static void readCommentEndDash(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.consume();
    switch (c) {
        case '-':
            t.transition(CommentEnd);
            break;
        case nullChar:
            t.error(this);
            t.commentPending.append('-').append(replacementChar);
            t.transition(Comment);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append('-').append(c);
            t.transition(Comment);
    }
}

private static void readCommentEndBang(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.consume();
    switch (c) {
        case '-':
            t.commentPending.append("--!");
            t.transition(CommentEndDash);
            break;
        case '>':
            t.emitCommentPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            t.commentPending.append("--!").append(replacementChar);
            t.transition(Comment);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append("--!").append(c);
            t.transition(Comment);
    }
}

private static void readDoctypeSystemIdentifier_doubleQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.consume();
    switch (c) {
        case '"':
            t.transition(AfterDoctypeSystemIdentifier);
            break;
        case nullChar:
            t.error(this);
            t.doctypePending.systemIdentifier.append(replacementChar);
            break;
        case '>':
            t.error(this);
            t.doctypePending.forceQuirks = true;
            t.emitDoctypePending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.doctypePending.forceQuirks = true;
            t.emitDoctypePending();
            t.transition(Data);
            break;
        default:
            t.doctypePending.systemIdentifier.append(c);
    }
}

private static void readDoctypeSystemIdentifier_singleQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.consume();
    switch (c) {
        case '\'':
            t.transition(AfterDoctypeSystemIdentifier);
            break;
        case nullChar:
            t.error(this);
            t.doctypePending.systemIdentifier.append(replacementChar);
            break;
        case '>':
            t.error(this);
            t.doctypePending.forceQuirks = true;
            t.emitDoctypePending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.doctypePending.forceQuirks = true;
            t.emitDoctypePending();
            t.transition(Data);
            break;
        default:
            t.doctypePending.systemIdentifier.append(c);
    }
}

// Cláusulas de Guarda
private static void read(Tokeniser t, CharacterReader r) {
    switch (this) {
        case Data:
            readData(t, r);
            break;
        case DataWhitespace:
            readDataWhitespace(t, r);
            break;
        case CharacterReferenceInData:
            readCharRef(t, CharacterReferenceInData);
            break;
        case Rcdata:
            readRcdata(t, r);
            break;
        case CharacterReferenceInRcdata:
            readCharRef(t, CharacterReferenceInRcdata);
            break;
        case Rawtext:
            readRawData(t, r, Rawtext, RawtextLessthanSign);
            break;
        case Script