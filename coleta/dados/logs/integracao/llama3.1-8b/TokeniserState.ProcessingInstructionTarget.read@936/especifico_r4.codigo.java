public enum TokeniserState {
    // ...

    private static final String TAG_NAME_CHARS = "[\\t\\n\\r\\f\\s\"'<>]";
    private static final String ATTRIBUTE_NAME_CHARS = "[\\t\\n\\r\\f\\s\"'<>/=]";
    private static final String ATTRIBUTE_VALUE_UNQUOTED = "[\\t\\n\\r\\f\\s\"&'<>=`]";
    private static final String DOCTYPE_PUBLIC_ID = "\"[^\"]*\"|'[^']*'";
    private static final String DOCTYPE_SYSTEM_ID = "\"[^\"]*\"|'[^']*'";

    // ...

    public void read(Tokeniser t, CharacterReader r) {
        switch (r.current()) {
            case '&':
                advanceTransition(CharacterReferenceInData);
                break;
            case '<':
                advanceTransition(TagOpen);
                break;
            case nullChar:
                error(this); // NOT replacement character (oddly?)
                emit(r.consume());
                break;
            case eof:
                emit(new Token.EOF());
                break;
            default:
                String data = r.consumeData();
                emit(data);
                break;
        }
    }

    // ...

    public void read(TagOpen) {
        if (r.matchConsumeIgnoreCase("DOCTYPE")) {
            advanceTransition(Doctype);
        } else {
            if (r.matchesAsciiAlpha()) {
                createTagPending(true);
                transition(TagName);
            } else {
                error(this);
                emit('<'); // char that got us here
                transition(Data);
            }
        }
    }

    // ...

    public void read(TagName) {
        String tagName = r.consumeTagName();
        tagPending.appendTagName(tagName);

        switch (r.current()) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                transition(BeforeAttributeName);
                break;
            case '/':
                transition(SelfClosingStartTag);
                break;
            case '>':
                emitTagPending();
                transition(Data);
                break;
            case nullChar: // replacement
                tagPending.appendTagName(replacementStr);
                break;
            case eof: // should emit pending tag?
                eofError(this);
                transition(Data);
                break;
            default: // buffer underrun
                tagPending.appendTagName(r.current());
        }
    }

    // ...

    public void read(AttributeName) {
        int pos = r.pos();
        String name = r.consumeToAnySorted(ATTRIBUTE_NAME_CHARS);
        tagPending.appendAttributeName(name, pos, r.pos());

        switch (r.current()) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                transition(AfterAttributeName);
                break;
            case '/':
                transition(SelfClosingStartTag);
                break;
            case '=':
                transition(BeforeAttributeValue);
                break;
            case '>':
                emitTagPending();
                transition(Data);
                break;
            case eof:
                eofError(this);
                transition(Data);
                break;
            case '"':
            case '\'':
            case '<':
                error(this);
                tagPending.appendAttributeName(r.current(), pos, r.pos());
                break;
            default: // buffer underrun
                tagPending.appendAttributeName(r.current(), pos, r.pos());
        }
    }

    // ...

    public void read(BeforeAttributeValue) {
        char c = r.current();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                r.advance();
                break;
            case '"':
                r.advance();
                transition(AttributeValue_doubleQuoted);
                break;
            case '\'':
                r.advance();
                transition(AttributeValue_singleQuoted);
                break;
            case eof:
                eofError(this);
                emit(new Token.EOF());
                transition(Data);
                break;
            case '>':
                error(this);
                r.advance();
                emitTagPending();
                transition(Data);
                break;
            default:
                transition(AttributeValue_unquoted);
        }
    }

    // ...

    public void read(ProcesssingInstructionOpen) {
        if (r.matchesAsciiAlpha() || r.matches('_')) {
            createPiPending();
            transition(ProcessingInstructionTarget);
        } else if (r.isEmpty()) {
            eofError(this);
            emit(new Token.EOF());
        } else {
            error(this);
            createBogusCommentPending();
            commentPending.append('?');
            transition(BogusComment);
        }
    }

    // ...

    public void read(ProcesssingInstructionTarget) {
        char c = r.current();
        if (isProcessingInstructionWhitespace(this, c) || c == '?' || c == '>') {
            String target = piPending.target();
            if (syntax == xml) {
                if (target.isEmpty() || c == '>') {
                    error(this);
                    createBogusCommentPending();
                    commentPending.append('?').append(target);
                    transition(BogusComment);
                } else if (equalsIgnoreAsciiCase(target, "xml")) {
                    // XML declarations retain their attribute-backed XmlDeclaration representation
                    Token.XmlDecl decl = createXmlDeclPending(false);
                    decl.name(target);
                    transition(BeforeAttributeName);
                } else if (c == '?') {
                    piPending.dataStartPos = r.pos();
                    r.advance();
                    transition(ProcessingInstructionQuestionable);
                } else {
                    transition(AfterProcessingInstructionTarget);
                }
            } else {
                if (equalsIgnoreAsciiCase(target, "xml") || equalsIgnoreAsciiCase(target, "xml-stylesheet")) {
                    error(this);
                    createBogusCommentPending();
                    commentPending.append('?').append(target);
                    transition(BogusComment);
                } else {
                    transition(AfterProcessingInstructionTarget);
                }
            }
        } else if (r.isEmpty()) {
            eofError(this);
            emit(new Token.EOF());
        } else if (syntax == xml || isHtmlProcessingInstructionTarget(c)) {
            piPending.target.append(r.consume());
        } else {
            error(this);
            createBogusCommentPending();
            commentPending.append('?').append(piPending.target());
            transition(BogusComment);
        }
    }

    // ...

    public void read(Doctype) {
        char c = r.current();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                advanceTransition(BeforeDoctypeName);
                break;
            case '>':
                transition(BeforeDoctypeName); // reconsume to report the missing name
                break;
            case eof:
                eofError(this);
                createDoctypePending();
                doctypePending.forceQuirks = true;
                emitDoctypePending();
                transition(Data);
                break;
            default:
                error(this);
                transition(BeforeDoctypeName);
        }
    }

    // ...

    public void read(BeforeDoctypeName) {
        if (r.matchesAsciiAlpha()) {
            createDoctypePending();
            transition(DoctypeName);
            return;
        }
        char c = r.current();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                r.advance();
                break;
            case nullChar:
                error(this);
                createDoctypePending();
                doctypePending.name.append(replacementChar);
                advanceTransition(DoctypeName);
                break;
            case '>':
                error(this);
                createDoctypePending();
                doctypePending.forceQuirks = true;
                r.advance();
                emitDoctypePending();
                transition(Data);
                break;
            case eof:
                eofError(this);
                createDoctypePending();
                doctypePending.forceQuirks = true;
                emitDoctypePending();
                transition(Data);
                break;
            default:
                createDoctypePending();
                doctypePending.name.append(c);
                advanceTransition(DoctypeName);
        }
    }

    // ...

    public void read(DoctypeName) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            doctypePending.name.append(name);
            return;
        }
        char c = r.consume();
        switch (c) {
            case '>':
                emitDoctypePending();
                transition(Data);
                break;
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                transition(AfterDoctypeName);
                break;
            case nullChar:
                error(this);
                doctypePending.name.append(replacementChar);
                break;
            case eof:
                eofError(this);
                doctypePending.forceQuirks = true;
                emitDoctypePending();
                transition(Data);
                break;
            default:
                doctypePending.name.append(c);
        }
    }

    // ...

    public void read(BetweenDoctypePublicAndSystemIdentifiers) {
        char c = r.consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                break;
            case '>':
                emitDoctypePending();
                transition(Data);
                break;
            case '[':
                if (syntax == xml) {
                    doctypePending.sawInternalSubset = true;
                    transition(DoctypeInternalSubset);
                    break;
                }
                r.unconsume();
                error(this);
                transition(BogusDoctype);
                // NOT force quirks
                break;
            case eof:
                eofError(this);
                doctypePending.forceQuirks = true;
                emitDoctypePending();
                transition(Data);
                break;
            default:
                r.unconsume();
                error(this);
                transition