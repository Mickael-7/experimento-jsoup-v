// ...

private void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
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

private void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

private void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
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

private void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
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

// ...

private void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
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

// ...

private void readProcessingInstructionData(Tokeniser t, CharacterReader r) {
    char c = r.current();
    if (c == '?') {
        r.advance();
        t.transition(ProcessingInstructionQuestionable);
    } else if (t.syntax != xml && c == '>') {
        r.advance();
        t.transition(Data);
        t.emitPiPending();
    } else if (r.isEmpty()) {
        t.eofError(this);
        t.emit(new Token.EOF());
    } else {
        t.piPending.append(r.consume());
    }
}

private void readProcessingInstructionQuestionable(Tokeniser t, CharacterReader r) {
    if (r.matches('>')) {
        r.advance();
        t.transition(Data);
        t.emitPiPending();
    } else if (r.isEmpty()) {
        t.eofError(this);
        t.emit(new Token.EOF());
    } else {
        t.piPending.append('?');
        t.transition(ProcessingInstructionData);
    }
}

// ...

private void readCommentStart(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '-':
            t.transition(CommentStartDash);
            break;
        case nullChar:
            t.error(this);
            t.commentPending.append(replacementChar);
            t.transition(Comment);
            break;
        case '>':
            t.error(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            r.unconsume();
            t.transition(Comment);
    }
}

private void readCommentStartDash(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '-':
            r.advance();
            t.transition(CommentEnd);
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

private void readComment(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '-':
            t.advanceTransition(CommentEndDash);
            break;
        case nullChar:
            t.error(this);
            r.advance();
            t.commentPending.append(replacementChar);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append(r.consumeToAny('-', nullChar));
    }
}

private void readCommentEndDash(Tokeniser t, CharacterReader r) {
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

private void readCommentEnd(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '>':
            t.emitCommentPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            t.commentPending.append("--").append(replacementChar);
            t.transition(Comment);
            break;
        case '!':
            t.transition(CommentEndBang);
            break;
        case '-':
            t.commentPending.append('-');
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append("--").append(c);
            t.transition(Comment);
    }
}

private void readCommentEndBang(Tokeniser t, CharacterReader r) {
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