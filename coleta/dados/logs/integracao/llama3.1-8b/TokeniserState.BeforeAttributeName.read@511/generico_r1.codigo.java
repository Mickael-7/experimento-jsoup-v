enum TokeniserState {
    // ...

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            t.tagPending = t.getTagPending();

            char currentChar = r.current();
            switch (currentChar) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    break; // ignore whitespace
                case '/':
                    t.transition(SelfClosingStartTag);
                    break;
                case '>':
                    t.emitTagPending();
                    t.transition(Data);
                    break;
                case nullChar:
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(replacementChar, r.pos()-1, r.pos());
                    t.transition(AttributeName);
                    break;
                case eof:
                    t.eofError(this);
                    t.transition(Data);
                    break;
                case '"':
                case '\'':
                case '=':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(currentChar, r.pos()-1, r.pos());
                    t.transition(AttributeName);
                    break;
                case '?': // Handle trailing ? in <?xml...?>
                    if (t.tagPending instanceof Token.XmlDecl)
                        break;
                    // otherwise fall through to default
                default: // A-Z, anything else
                    t.tagPending.newAttribute();
                    currentReader.unconsume();
                    t.transition(AttributeName);
            }
        }
    },
    // ...
}

enum TokeniserState {
    // ...

    BeforeDoctypeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            t.doctypePending = t.getDoctypePending();

            char currentChar = r.current();
            switch (currentChar) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    break; // ignore whitespace
                case '>':
                    t.error(this);
                    t.createDoctypePending();
                    t.doctypePending.forceQuirks = true;
                    r.advance();
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                case nullChar:
                    t.error(this);
                    t.createDoctypePending();
                    t.doctypePending.name.append(replacementChar);
                    t.advanceTransition(DoctypeName);
                    break;
                case eof:
                    t.eofError(this);
                    t.createDoctypePending();
                    t.doctypePending.forceQuirks = true;
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                default:
                    t.createDoctypePending();
                    t.doctypePending.name.append(currentChar);
                    t.advanceTransition(DoctypeName);
            }
        }
    },
    // ...
}

enum TokeniserState {
    // ...

    AfterDoctypePublicIdentifier {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            t.doctypePending = t.getDoctypePending();

            char currentChar = r.current();
            switch (currentChar) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    break;
                case '>':
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                case '"':
                    t.error(this);
                    // system id empty
                    t.transition(DoctypeSystemIdentifier_doubleQuoted);
                    break;
                case '\'':
                    t.error(this);
                    // system id empty
                    t.transition(DoctypeSystemIdentifier_singleQuoted);
                    break;
                case eof:
                    t.eofError(this);
                    t.doctypePending.forceQuirks = true;
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                default:
                    r.unconsume();
                    t.error(this);
                    t.transition(BogusDoctype);
            }
        }
    },
    // ...
}

enum TokeniserState {
    // ...

    BeforeAttributeValue {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            t.tagPending = t.getTagPending();

            char currentChar = r.current();
            switch (currentChar) {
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
    },
    // ...
}

enum TokeniserState {
    // ...

    AttributeValue_doubleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            t.tagPending = t.getTagPending();

            char currentChar = r.current();
            switch (currentChar) {
                case '"':
                    t.transition(AfterAttributeValue_quoted);
                    break;
                case nullChar:
                    t.error(this);
                    t.tagPending.appendAttributeValue(replacementChar, r.pos(), r.pos());
                    break;
                case '>':
                    t.error(this);
                    t.emit(r.consume());
                    t.transition(AfterAttributeValue_quoted);
                    break;
                case eof:
                    t.eofError(this);
                    t.transition(Data);
                    break;
                default:
                    t.tagPending.appendAttributeValue(currentChar, r.pos(), r.pos());
            }
        }
    },
    // ...
}

enum TokeniserState {
    // ...

    AttributeValue_singleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            t.tagPending = t.getTagPending();

            char currentChar = r.current();
            switch (currentChar) {
                case '\'':
                    t.transition(AfterAttributeValue_quoted);
                    break;
                case nullChar:
                    t.error(this);
                    t.tagPending.appendAttributeValue(replacementChar, r.pos(), r.pos());
                    break;
                case '>':
                    t.error(this);
                    t.emit(r.consume());
                    t.transition(AfterAttributeValue_quoted);
                    break;
                case eof:
                    t.eofError(this);
                    t.transition(Data);
                    break;
                default:
                    t.tagPending.appendAttributeValue(currentChar, r.pos(), r.pos());
            }
        }
    },
    // ...
}

enum TokeniserState {
    // ...

    AttributeValue_unquoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            t.tagPending = t.getTagPending();

            char currentChar = r.current();
            switch (currentChar) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    t.transition(BeforeAttributeName);
                    break;
                case '&':
                    int[] ref = t.consumeCharacterReference('>', true, false);
                    if (ref != null)
                        t.tagPending.appendAttributeValue(ref, r.pos(), r.pos());
                    else
                        t.tagPending.appendAttributeValue('&', r.pos(), r.pos());
                    break;
                case '>':
                    t.emitTagPending();
                    t.transition(Data);
                    break;
                case nullChar:
                    t.error(this);
                    t.tagPending.appendAttributeValue(replacementChar, r.pos(), r.pos());
                    break;
                case eof:
                    t.eofError(this);
                    t.transition(Data);
                    break;
                case '"':
                case '\'':
                case '<':
                case '=':
                case '`':
                    t.error(this);
                    t.tagPending.appendAttributeValue(currentChar, r.pos(), r.pos());
                    break;
                default:
                    t.tagPending.appendAttributeValue(currentChar, r.pos(), r.pos());
            }
        }
    },
    // ...
}

enum TokeniserState {
    // ...

    Comment {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            t.commentPending = t.getCommentPending();

            char currentChar = r.current();
            switch (currentChar) {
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
                    t.commentPending.append(currentReader.consumeToAny('-', nullChar));
            }
        }
    },
    // ...
}

enum TokeniserState {
    // ...

    CommentEndDash {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            t.commentPending = t.getCommentPending();

            char currentChar = r.current();
            switch (currentChar) {
                case '-':
                    t.transition(CommentEnd);
                    break;
                case nullChar:
                    t.error(this);
                    t.commentPending.append('-').append(replacementChar);
                    t.transition(Comment);