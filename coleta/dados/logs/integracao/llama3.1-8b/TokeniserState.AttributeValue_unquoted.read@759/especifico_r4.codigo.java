abstract class TokeniserState {
    // ...

    private static final char nullChar = '\u0000';
    private static final char eof = CharacterReader.EOF;

    // ...

    // Extrair Função
    private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        // ...
    }

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        // ...
    }

    private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
        // ...
    }

    private static void readCharRef(Tokeniser t, TokeniserState advance) {
        // ...
    }

    private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        // ...
    }

    // Decompor Condicional
    private static boolean isProcessingInstructionWhitespace(Tokeniser tokeniser, char c) {
        return c == '\t' || c == '\n' || c == '\r' || c == ' ' || tokeniser.syntax != xml && c == '\f';
    }

    private static boolean isHtmlProcessingInstructionTarget(char c) {
        return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' || c == '_';
    }

    private static boolean isCustomEndTagNameChar(char c) {
        return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
    }

    // Substituir Condicional Aninhada por Cláusulas de Guarda
    private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
        if (r.matchesAsciiAlpha()) {
            t.createTagPending(false);
            t.transition(endTagNameState);
        } else {
            t.emit("</");
            t.transition(textState);
        }
    }

    // Extrair Condicional
    private static boolean isCustomEndTagNameChar(char c) {
        return !isHtmlProcessingInstructionTarget(c) && !StringUtil.isWhitespace(c);
    }

    private static boolean isHtmlProcessingInstructionTarget(char c) {
        return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' || c == '_';
    }

    private static boolean isProcessingInstructionWhitespace(Tokeniser tokeniser, char c) {
        return c == '\t' || c == '\n' || c == '\r' || c == ' ' || tokeniser.syntax != xml && c == '\f';
    }

    // Método refatorado
    @Override
    void read(Tokeniser t, CharacterReader r) {
        switch (r.current()) {
            case '&':
                advanceTransition(t, CharacterReferenceInData);
                break;
            case '<':
                advanceTransition(t, TagOpen);
                break;
            case nullChar:
                error(this, t, r);
                break;
            case eof:
                emitEOF(t);
                break;
            default:
                String data = r.consumeData();
                emit(data);
                break;
        }
    }

    // Novos métodos privados
    private void error(TokeniserState state, Tokeniser t, CharacterReader r) {
        t.error(state);
        r.advance();
        emit(replacementChar);
    }

    private void emitEOF(Tokeniser t) {
        t.emit(new Token.EOF());
    }

    private void emit(String data) {
        t.emit(data);
    }

    private void advanceTransition(Tokeniser t, TokeniserState state) {
        t.advanceTransition(state);
    }
}