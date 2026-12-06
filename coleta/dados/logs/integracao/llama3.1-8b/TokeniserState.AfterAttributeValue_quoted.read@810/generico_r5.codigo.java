private static void read(Tokeniser t, CharacterReader r) {
    switch (t.state) {
        case Data:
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
                    String data = r.consumeData();
                    t.emit(data);
                    break;
            }
            break;
        case DataWhitespace:
            // jsoup special: split batched Data characters where the spec handles them one by one.
            // After </script>, InHead puts the space in " -->" in the head and "-->" in the body.
            char c = r.current();
            if (StringUtil.isWhitespace(c)) {
                t.emit(r.consumeWhitespace());
            } else if (c == '&' && t.isWhitespaceReference()) {
                // whitespace references eg &#32; will extend this run; others will unread until after the whitespace token
                r.advance();
                int[] ref = t.consumeCharacterReference(null, false, false);
                assert ref != null;
                t.emit(ref);
            } else {
                t.transition(Data);
                // splitting before a null could leave a stray space before a later frameset
                if (c != nullChar && t.charPending.data.hasData()) t.emitCharacters();
            }
            break;
        case CharacterReferenceInData:
            // from & in data
            readCharRef(t, Data);
            break;
        case Rcdata:
            /// handles data in title, textarea etc
            switch (r.current()) {
                case '&':
                    t.advanceTransition(CharacterReferenceInRcdata);
                    break;
                case '<':
                    t.advanceTransition(RcdataLessthanSign);
                    break;
                case nullChar:
                    t.error(this);
                    r.advance();
                    t.emit(replacementChar);
                    break;
                case eof:
                    t.emit(new Token.EOF());
                    break;
                default:
                    String data = r.consumeData();
                    t.emit(data);
                    break;
            }
            break;
        case CharacterReferenceInRcdata:
            readCharRef(t, Rcdata);
            break;
        case Rawtext:
            readRawData(t, r, this, RawtextLessthanSign);
            break;
        case ScriptData:
            readRawData(t, r, this, ScriptDataLessthanSign);
            break;
        case PLAINTEXT:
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
            break;
        case TagOpen:
            // from < in data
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
            break;
        case EndTagOpen:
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
            break;
        case TagName:
            // from < or </ in data, will have start or end tag pending
            // previous TagOpen state did NOT consume, will have a letter char in current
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
            break;
        case RcdataLessthanSign:
            // from < in rcdata
            if (r.matches('/')) {
                t.advanceTransition(RCDATAEndTagOpen);
            } else {
                t.emit('<');
                t.transition(Rcdata);
            }
            break;
        case RCDATAEndTagOpen:
            readEndTag(t, r, RCDATAEndTagName, Rcdata);
            break;
        case RCDATAEndTagName:
            handleDataEndTag(t, r, Rcdata);
            break;
        case RawtextLessthanSign:
            if (r.matches('/')) {
                t.advanceTransition(RawtextEndTagOpen);
            } else {
                t.emit('<');
                t.transition(Rawtext);
            }
            break;
        case RawtextEndTagOpen:
            readEndTag(t, r, RawtextEndTagName, Rawtext);
            break;
        case RawtextEndTagName:
            handleDataEndTag(t, r, Rawtext);
            break;
        case ScriptDataLessthanSign:
            switch (r.current()) {
                case '/':
                    r.advance();
                    t.transition(ScriptDataEndTagOpen);
                    break;
                case '!':
                    r.advance();
                    t.emit("<!");
                    t.transition(ScriptDataEscapeStart);
                    break;
                default:
                    t.emit('<');
                    t.transition(ScriptData);
            }
            break;
        case ScriptDataEndTagOpen:
            readEndTag(t, r, ScriptDataEndTagName, ScriptData);
            break;
        case ScriptDataEndTagName:
            handleDataEndTag(t, r, ScriptData);
            break;
        case ScriptDataEscapeStart:
            if (r.matches('-')) {
                t.emit('-');
                t.advanceTransition(ScriptDataEscapeStartDash);
            } else {
                t.transition(ScriptData);
            }
            break;
        case ScriptDataEscapeStartDash:
            if (r.matches('-')) {
                t.emit('-');
                t.advanceTransition(ScriptDataEscapedDashDash);
            } else {
                t.transition(ScriptData);
            }
            break;
        case ScriptDataEscaped:
            if (r.isEmpty()) {
                t.eofError(this);
                t.transition(Data);
                return;
            }

            switch (r.current()) {
                case '-':
                    t.emit('-');
                    t.advanceTransition(ScriptDataEscapedDash);
                    break;
                case '<':
                    t.advanceTransition(ScriptDataEscapedLessthanSign);
                    break;
                case nullChar:
                    t.error(this);
                    r.advance();
                    t.emit(replacementChar);
                    break;
                default:
                    String data = r.consumeToAny('-', '<', nullChar);
                    t.emit(data);
            }
            break;
        case ScriptDataEscapedDash:
            if (r.isEmpty()) {
                t.eofError(this);
                t.transition(Data);
                return;
            }

            char c2 = r.consume();
            switch (c2) {
                case '-':
                    t.emit(c2);
                    t.transition(ScriptDataEscapedDashDash);
                    break;
                case '<':
                    t.emit(c2);
                    t.transition(ScriptDataEscapedLessthanSign);
                    break;
                case nullChar:
                    t.error(this);
                    r.advance();
                    t.emit(replacementChar);
                    break;
                case eof:
                    t.eofError(this);
                    t.transition(Data);
                    break;
                default:
                    t.emit(c2);
                    t.transition(ScriptDataEscaped);
            }
            break;
        case ScriptDataEscapedDashDash:
            if (r.isEmpty()) {
                t.eofError(this);
                t.transition(Data);
                return;
            }

            char c3 = r.consume();
            switch (c3) {
                case '-':
                    t.emit(c3);
                    break;
                case '<':
                    t.emit(c3);
                    t.transition(ScriptDataEscapedLessthanSign);
                    break;
                case '>':
                    t.emit(c3);
                    t.transition(ScriptData);
                    break;
                case nullChar:
                    t.error(this);
                    r.advance();
                    t.emit(replacementChar);
                    break;
                case eof:
                    t.eofError(this);
                    t.transition(Data);
                    break;
                default:
                    t.emit(c3);
                    t.transition(ScriptDataEscaped);
            }
            break;
        case ScriptDataEscapedLessthanSign:
            if (r.matches('/')) {
                t.emit('/');
                t.createTempBuffer();
                t.advanceTransition(ScriptDataDoubleEscapeEnd);
            } else {
                t.transition(ScriptDataEscaped);
            }
            break;
        case ScriptDataDoubleEscapeStart:
            handleDataDoubleEscapeTag(t, r, ScriptDataDoubleEscaped, ScriptDataEscaped);
            break;
        case ScriptDataDoubleEscaped:
            char c4