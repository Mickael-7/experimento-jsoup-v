package org.jsoup.parser;

import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.DocumentType;

import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;

/**
 * States and transition activations for the Tokeniser.
 */
enum TokeniserState {
    Data {
        // in data state, gather characters until a character reference or tag is found
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.current() == '&') {
                t.advanceTransition(CharacterReferenceInData);
                return;
            }
            if (r.current() == '<') {
                t.advanceTransition(TagOpen);
                return;
            }
            if (r.current() == nullChar) {
                t.error(this); // NOT replacement character (oddly?)
                t.emit(r.consume());
                return;
            }
            if (r.current() == eof) {
                t.emit(new Token.EOF());
                return;
            }
            String data = r.consumeData();
            t.emit(data);
        }
    },
    DataWhitespace {
        // jsoup special: split batched Data characters where the spec handles them one by one.
        // After </script>, InHead puts the space in " -->" in the head and "-->" in the body.
        @Override
        void read(Tokeniser t, CharacterReader r) {
            if (StringUtil.isWhitespace(r.current())) {
                t.emit(r.consumeWhitespace());
                return;
            }
            if (r.current() == '&' && t.isWhitespaceReference()) {
                // whitespace references eg &#32; will extend this run; others will unread until after the whitespace token
                r.advance();
                int[] ref = t.consumeCharacterReference(null, false, false);
                assert ref != null;
                t.emit(ref);
                return;
            }
            t.transition(Data);
            // splitting before a null could leave a stray space before a later frameset
            if (r.current() != nullChar && t.charPending.data.hasData()) t.emitCharacters();
        }
    },
    CharacterReferenceInData {
        // from & in data
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    },
    Rcdata { // Rcdata has text with character references
        /// handles data in title, textarea etc
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.current() == '&') {
                t.advanceTransition(CharacterReferenceInRcdata);
                return;
            }
            if (r.current() == '<') {
                t.advanceTransition(RcdataLessthanSign);
                return;
            }
            if (r.current() == nullChar) {
                t.error(this);
                r.advance();
                t.emit(replacementChar);
                return;
            }
            if (r.current() == eof) {
                t.emit(new Token.EOF());
                return;
            }
            String data = r.consumeData();
            t.emit(data);
        }
    },
    CharacterReferenceInRcdata {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Rcdata);
        }
    },
    Rawtext {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, this, RawtextLessthanSign);
        }
    },
    ScriptData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, this, ScriptDataLessthanSign);
        }
    },
    PLAINTEXT {
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.current() == nullChar) {
                t.error(this);
                r.advance();
                t.emit(replacementChar);
                return;
            }
            if (r.current() == eof) {
                t.emit(new Token.EOF());
                return;
            }
            String data = r.consumeTo(nullChar);
            t.emit(data);
        }
    },
    TagOpen {
        // from < in data
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.current() == '!') {
                t.advanceTransition(MarkupDeclarationOpen);
                return;
            }
            if (r.current() == '/') {
                t.advanceTransition(EndTagOpen);
                return;
            }
            if (r.current() == '?') {
                t.advanceTransition(ProcessingInstructionOpen);
                return;
            }
            if (r.matchesAsciiAlpha()) {
                t.createTagPending(true);
                t.transition(TagName);
                return;
            }
            t.error(this);
            t.emit('<'); // char that got us here
            t.transition(Data);
        }
    },
    EndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.isEmpty()) {
                t.eofError(this);
                t.emit("</");
                t.transition(Data);
                return;
            }
            if (r.matchesAsciiAlpha()) {
                t.createTagPending(false);
                t.transition(TagName);
                return;
            }
            if (r.matches('>')) {
                t.error(this);
                t.advanceTransition(Data);
                return;
            }
            t.error(this);
            t.createBogusCommentPending();
            t.transition(BogusComment);
        }
    },
    TagName {
        // from < or </ in data, will have start or end tag pending
        @Override void read(Tokeniser t, CharacterReader r) {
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
                    return;
                case '/':
                    t.transition(SelfClosingStartTag);
                    return;
                case '>':
                    t.emitTagPending();
                    t.transition(Data);
                    return;
                case nullChar: // replacement
                    t.tagPending.appendTagName(replacementStr);
                    return;
                case eof: // should emit pending tag?
                    t.eofError(this);
                    t.transition(Data);
                    return;
                default: // buffer underrun
                    t.tagPending.appendTagName(c);
            }
        }
    },
    RcdataLessthanSign {
        // from < in rcdata
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.matches('/')) {
                t.advanceTransition(RCDATAEndTagOpen);
                return;
            }
            t.emit('<');
            t.transition(Rcdata);
        }
    },
    RCDATAEndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, RCDATAEndTagName, Rcdata);
        }
    },
    RCDATAEndTagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, Rcdata);
        }
    },
    RawtextLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.matches('/')) {
                t.advanceTransition(RawtextEndTagOpen);
                return;
            }
            t.emit('<');
            t.transition(Rawtext);
        }
    },
    RawtextEndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, RawtextEndTagName, Rawtext);
        }
    },
    RawtextEndTagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, Rawtext);
        }
    },
    ScriptDataLessthanSign {
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.current() == '/') {
                r.advance();
                t.transition(ScriptDataEndTagOpen);
                return;
            }
            if (r.current() == '!') {
                r.advance();
                t.emit("<!");
                t.transition(ScriptDataEscapeStart);
                return;
            }
            t.emit('<');
            t.transition(ScriptData);
        }
    },
    ScriptDataEndTagOpen {
        @Override void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, ScriptDataEndTagName, ScriptData);
        }
    },
    ScriptDataEndTagName {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, ScriptData);
        }
    },
    ScriptDataEscapeStart {
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.matches('-')) {
                t.emit('-');
                t.advanceTransition(ScriptDataEscapeStartDash);
                return;
            }
            t.transition(ScriptData);
        }
    },
    ScriptDataEscapeStartDash {
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.matches('-')) {
                t.emit('-');
                t.advanceTransition(ScriptDataEscapedDashDash);
                return;
            }
            t.transition(ScriptData);
        }
    },
    ScriptDataEscaped {
        @Override void read(Tokeniser t, CharacterReader r) {
            if (r.isEmpty()) {
                t.eofError(this);
                t.transition(Data);
                return;
            }

            char c = r.current();
            switch (c) {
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