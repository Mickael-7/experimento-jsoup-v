// Extrair Função
private static void readTagOpen(Tokeniser t, CharacterReader r) {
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

private static void readEndTagOpen(Tokeniser t, CharacterReader r) {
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

private static void readTagName(Tokeniser t, CharacterReader r) {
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
        case nullChar: // replacement
            t.tagPending.appendTagName(replacementStr);
            break;
        case eof: // should emit pending tag?
            t.eofError(this);
            t.transition(Data);
            break;
        default: // buffer underrun
            t.tagPending.appendTagName(c);
    }
}

private static void readAttributeName(Tokeniser t, CharacterReader r) {
    int pos = r.pos();
    String name = r.consumeToAnySorted(attributeNameCharsSorted); // spec deviate - consume and emit nulls in one hit vs stepping
    t.tagPending.appendAttributeName(name, pos, r.pos());

    pos = r.pos();
    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            t.transition(AfterAttributeName);
            break;
        case '/':
            t.transition(SelfClosingStartTag);
            break;
        case '=':
            t.transition(BeforeAttributeValue);
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        case '"':
        case '\'':
        case '<':
            t.error(this);
            t.tagPending.appendAttributeName(c, pos, r.pos());
            break;
        case '?':
            if (t.syntax == xml && t.tagPending instanceof Token.XmlDecl) {
                t.transition(AfterAttributeName);
                break;
            } // otherwise default - take it
        default: // buffer underrun
            t.tagPending.appendAttributeName(c, pos, r.pos());
    }
}

private static void readAfterAttributeName(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            break; // ignore
        case '/':
            t.transition(SelfClosingStartTag);
            break;
        case '=':
            t.transition(BeforeAttributeValue);
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeName(replacementChar, r.pos()-1, r.pos());
            t.transition(AttributeName);
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        case '"':
        case '\'':
        case '<':
            t.error(this);
            t.tagPending.newAttribute();
            t.tagPending.appendAttributeName(c, r.pos()-1, r.pos());
            t.transition(AttributeName);
            break;
        default: // A-Z, anything else
            t.tagPending.newAttribute();
            r.unconsume();
            t.transition(AttributeName);
    }
}

private static void readBeforeAttributeValue(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            r.advance();
            // ignore
            break;
        case '"':
            r.advance();
            t.transition(AttributeValue_doubleQuoted);
            break;
        case '\'':
            r.advance();
            t.transition(AttributeValue_singleQuoted);
            break;
        case eof:
            t.eofError(this);
            // follow html spec at eof and drop; but in xml we keep:
            if (t.syntax == xml && !t.attributeFragment)
                t.emitTagPending();
            else
                t.emit(new Token.EOF());
            t.transition(Data);
            break;
        case '>':
            t.error(this);
            r.advance();
            t.emitTagPending();
            t.transition(Data);
            break;
        default:
            t.transition(AttributeValue_unquoted);
    }
}

// Decompor Condicional
private static void readCharacterReferenceInData(Tokeniser t, CharacterReader r) {
    readCharRef(t, Data);
}

private static void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
private static void readTagOpen(Tokeniser t, CharacterReader r) {
    if (r.current() == '!') {
        t.advanceTransition(MarkupDeclarationOpen);
    } else if (r.current() == '/') {
        t.advanceTransition(EndTagOpen);
    } else if (r.current() == '?') {
        t.advanceTransition(ProcessingInstructionOpen);
    } else if (r.matchesAsciiAlpha()) {
        t.createTagPending(true);
        t.transition(TagName);
    } else {
        t.error(this);
        t.emit('<'); // char that got us here
        t.transition(Data);
    }
}

private static void readEndTagOpen(Tokeniser t, CharacterReader r) {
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

private static void readTagName(Tokeniser t, CharacterReader r) {
    String tagName = r.consumeTagName();
    t.tagPending.appendTagName(tagName);

    char c = r.consume();
    if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
        t.transition(BeforeAttributeName);
    } else if (c == '/') {
        t.transition(SelfClosingStartTag);
    } else if (c == '>') {
        t.emitTagPending();
        t.transition(Data);
    } else if (c == nullChar) {
        t.tagPending.appendTagName(replacementStr);
    } else if (c == eof) {
        t.eofError(this);
        t.transition(Data);
    } else {
        t.tagPending.appendTagName(c);
    }
}

private static void readAttributeName(Tokeniser t, CharacterReader r) {
    int pos = r.pos();
    String name = r.consumeToAnySorted(attributeNameCharsSorted); // spec deviate - consume and emit nulls in one hit vs stepping
    t.tagPending.appendAttributeName(name, pos, r.pos());

    pos = r.pos();
    char c = r.consume();
    if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
        t.transition(AfterAttributeName);
    } else if (c == '/') {
        t.transition(SelfClosingStartTag);
    } else if (c == '=') {
        t.transition(BeforeAttributeValue);
    } else if (c == '>') {
        t.emitTagPending();
        t.transition(Data);
    } else if (c == eof) {
        t.eofError(this);
        t.transition(Data);
    } else if (c == '"') {
        t.error(this);
        t.tagPending.appendAttributeName(c, pos, r.pos());
    } else if (c == '\'') {
        t.error(this);
        t.tagPending.appendAttributeName(c, pos, r.pos());
    } else if (c == '<') {
        t.error(this);
        t.tagPending.appendAttributeName(c, pos, r.pos());
    } else if (c == '?') {
        if (t.syntax == xml && t.tagPending instanceof Token.XmlDecl) {
            t.transition(AfterAttributeName);
        } else {
            t.error(this);
            t.tagPending.appendAttributeName(c, pos, r.pos());
        }
    } else {
        t.tagPending.appendAttributeName(c, pos, r.pos());
    }
}

private static