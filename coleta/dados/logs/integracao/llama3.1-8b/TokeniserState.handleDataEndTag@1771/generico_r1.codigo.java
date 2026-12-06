// Método refatorado para melhorar a qualidade do código
private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    // Verifica se o caractere atual é uma letra
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return;
    }

    // Verifica se o caractere atual é um caractere de fim de nome
    if (!r.isEmpty() && isCustomEndTagNameChar(r.current())) {
        r.advance();
        t.tagPending.appendTagName(r.current());
        return;
    }

    // Verifica se o caractere atual é o caractere '/' (indicando fim de tag)
    if (r.current() == '/') {
        r.advance();
        t.transition(SelfClosingStartTag);
        return;
    }

    // Verifica se o caractere atual é o caractere '>'
    if (r.current() == '>') {
        r.advance();
        t.emitTagPending();
        t.transition(elseTransition); // Reconsume o caractere atual no estado de texto
        return;
    }

    // Se nenhum dos casos acima for verdadeiro, emite o caractere '<' e o nome da tag, e retorna ao estado de texto
    t.emit("</");
    t.emit(t.tagPending.name());
    t.transition(elseTransition);
}

// Método para testar se o caractere é um caractere de fim de nome personalizado
private static boolean isCustomEndTagNameChar(char c) {
    return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
}