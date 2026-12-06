package org.jsoup.parser;

import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.DocumentType;

import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;

/**
 * States and transition activations for the Tokeniser.
 */
enum TokeniserState {
    Data {
        // in data state, gather characters until a character reference or tag is found
        @Override void read(Tokeniser t, CharacterReader r) {
            readData(t, r);
        }
    },
    DataWhitespace {
        // jsoup special: split batched Data characters where the spec handles them one by one.
        // After </script>, InHead puts the space in " -->" in the head and "-->" in the body.
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDataWhitespace(t, r);
        }
    },
    CharacterReferenceInData {
        // from & in data
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data, r);
        }
    },
    // ... (outros estados)

    // Método para ler dados em estado de dados
    private void readData(Tokeniser t, CharacterReader r) {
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
    }

    // Método para ler espaços em branco em estado de dados
    private void readDataWhitespace(Tokeniser t, CharacterReader r) {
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
    }

    // Método para ler referência de caractere
    private void readCharRef(Tokeniser t, TokeniserState advance, CharacterReader r) {
        readCharRef(t, advance);
    }

    // Método para ler caracteres em estado de dados
    private void readCharRef(Tokeniser t, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(advance);
    }

    // Método para ler dados em estado de RCDATA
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

    // Método para ler dados em estado de PLAINTEXT
    private void readPlainData(Tokeniser t, CharacterReader r) {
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
    }

    // Método para ler dados em estado de TagOpen
    private void readTagOpen(Tokeniser t, CharacterReader r) {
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
                    t.emit('<'); // char que nos levou aqui
                    t.transition(Data);
                }
                break;
        }
    }

    // Método para ler dados em estado de TagName
    private void readTagName(Tokeniser t, CharacterReader r) {
        // anterior TagOpen state não consumiu, terá um caractere de letra no atual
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
            case nullChar: // substituição
                t.tagPending.appendTagName(replacementStr);
                break;
            case eof: // deve emitir tag pendente?
                t.eofError(this);
                t.transition(Data);
                break;
            default: // buffer subestimado
                t.tagPending.appendTagName(c);
        }
    }

    // Método para ler dados em estado de Rcdata
    private void readRcdata(Tokeniser t, CharacterReader r) {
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
    }

    // Método para ler dados em estado de CharacterReferenceInRcdata
    private void readCharRefInRcdata(Tokeniser t, CharacterReader r) {
        readCharRef(t, Rcdata);
    }

    // Método para ler dados em estado de Rawtext
    private void readRawtext(Tokeniser t, CharacterReader r) {
        readRawData(t, r, this, RawtextLessthanSign);
    }

    // Método para ler dados em estado de ScriptData
    private void readScriptData(Tokeniser t, CharacterReader r) {
        readRawData(t, r, this, ScriptDataLessthanSign);
    }

    // Método para ler dados em estado de PLAINTEXT
    private void readPlainText(Tokeniser t, CharacterReader r) {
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
    }

    // Método para ler dados em estado de TagOpen
    private void readEndTagOpen(Tokeniser t, CharacterReader r) {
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

    // Método para ler dados em estado de TagName
    private void readTagName(Tokeniser t, CharacterReader r) {
        // anterior TagOpen state não consumiu, terá um caractere de letra no atual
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
            case nullChar: // substituição
                t.tagPending.appendTagName(replacementStr);
                break;
            case eof: // deve emitir tag pendente?
                t.eofError(this);
                t.transition(Data);
                break;
            default: // buffer subestimado
                t.tagPending.appendTagName(c);
        }
    }

    // Método para ler dados em estado de RcdataLessthanSign
    private void readRcdataLessthanSign(Tokeniser t, CharacterReader r) {
        if (r.matches('/')) {
            t.advanceTransition(RCDATAEndTagOpen);
        } else {
            t.emit('<');