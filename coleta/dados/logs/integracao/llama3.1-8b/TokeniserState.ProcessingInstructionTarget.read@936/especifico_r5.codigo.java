// Extrair Função
private static String consumeTagName(CharacterReader r) {
    return r.consumeToAnySorted(attributeNameCharsSorted);
}

private static String consumeAttributeQuoted(boolean singleQuoted) {
    return r.consumeAttributeQuoted(singleQuoted);
}

private static String consumeToAnySorted(char[] chars) {
    return r.consumeToAnySorted(chars);
}

private static String consumeLetterSequence(CharacterReader r) {
    return r.consumeLetterSequence();
}

private static String consumeRawData(CharacterReader r) {
    return r.consumeRawData();
}

private static String consumeData(CharacterReader r) {
    return r.consumeData();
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
private static void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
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

private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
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

// Refatorar método read
enum TokeniserState {
    // ...

    @Override
    void read(Tokeniser t, CharacterReader r) {
        char c = r.current();

        switch (this) {
            case Data:
                handleData(t, r);
                break;
            case DataWhitespace:
                handleDataWhitespace(t, r);
                break;
            case CharacterReferenceInData:
                readCharRef(t, Data);
                break;
            case Rcdata:
                handleRcdata(t, r);
                break;
            case CharacterReferenceInRcdata:
                readCharRef(t, Rcdata);
                break;
            case Rawtext:
                readRawData(t, r, Rawtext, RawtextLessthanSign);
                break;
            case ScriptData:
                readRawData(t, r, ScriptData, ScriptDataLessthanSign);
                break;
            case PLAINTEXT:
                handlePlainText(t, r);
                break;
            case TagOpen:
                handleTagOpen(t, r);
                break;
            case EndTagOpen:
                handleEndTagOpen(t, r);
                break;
            case TagName:
                handleTagName(t, r);
                break;
            case RcdataLessthanSign:
                handleRcdataLessthanSign(t, r);
                break;
            case RCDATAEndTagOpen:
                readEndTag(t, r, RCDATAEndTagName, Rcdata);
                break;
            case RCDATAEndTagName:
                handleDataEndTag(t, r, RCDATAEndTagOpen);
                break;
            case RawtextLessthanSign:
                handleRawtextLessthanSign(t, r);
                break;
            case RawtextEndTagOpen:
                readEndTag(t, r, RawtextEndTagName, Rawtext);
                break;
            case RawtextEndTagName:
                handleDataEndTag(t, r, RawtextEndTagOpen);
                break;
            case ScriptDataLessthanSign:
                handleScriptDataLessthanSign(t, r);
                break;
            case ScriptDataEndTagOpen:
                readEndTag(t, r, ScriptDataEndTagName, ScriptData);
                break;
            case ScriptDataEndTagName:
                handleDataEndTag(t, r, ScriptDataEndTagOpen);
                break;
            case ScriptDataEscapeStart:
                handleScriptDataEscapeStart(t, r);
                break;
            case ScriptDataEscapeStartDash:
                handleScriptDataEscapeStartDash(t, r);
                break;
            case ScriptDataEscaped:
                handleScriptDataEscaped(t, r);
                break;
            case ScriptDataEscapedDash:
                handleScriptDataEscapedDash(t, r);
                break;
            case ScriptDataEscapedDashDash:
                handleScriptDataEscapedDashDash(t, r);
                break;
            case ScriptDataDoubleEscapeStart:
                handleScriptDataDoubleEscapeStart(t, r);
                break;
            case ScriptDataDoubleEscaped:
                handleScriptDataDoubleEscaped(t, r);
                break;
            case ScriptDataDoubleEscapedDash:
                handleScriptDataDoubleEscapedDash(t, r);
                break;
            case ScriptDataDoubleEscapedDashDash:
                handleScriptDataDoubleEscapedDashDash(t, r);
                break;
            case ScriptDataDoubleEscapedLessthanSign:
                handleScriptDataDoubleEscapedLessthanSign(t, r);
                break;
            case ScriptDataDoubleEscapeEnd:
                handleScriptDataDoubleEscapeEnd(t, r);
                break;
            case BeforeAttributeName:
                handleBeforeAttributeName(t, r);
                break;
            case AttributeName:
                handleAttributeName(t, r);
                break;
            case AfterAttributeName:
                handleAfterAttributeName(t, r);
                break;
            case BeforeAttributeValue:
                handleBeforeAttributeValue(t, r);
                break;
            case AttributeValue_doubleQuoted:
                handleAttributeValue_doubleQuoted(t, r);
                break;
            case AttributeValue_singleQuoted:
                handleAttributeValue_singleQuoted(t, r);
                break;
            case AttributeValue_unquoted:
                handleAttributeValue_unquoted(t, r);
                break;
            case AfterAttributeValue_quoted:
                handleAfterAttributeValue_quoted(t, r);
                break;
            case SelfClosingStartTag:
                handleSelfClosingStartTag(t, r);
                break;
            case BogusComment:
                handleBogusComment(t, r);
                break;
            case MarkupDeclarationOpen:
                handleMarkupDeclarationOpen(t, r);
                break;
            case ProcessingInstructionOpen:
                handleProcessingInstructionOpen(t, r);
                break;
            case ProcessingInstructionTarget:
                handleProcessingInstructionTarget(t, r);
                break;
            case AfterProcessingInstructionTarget:
                handleAfterProcessingInstructionTarget(t, r);
                break;
            case ProcessingInstructionData:
                handleProcessingInstructionData(t, r);
                break;
            case ProcessingInstructionQuestionable:
                handleProcessingInstructionQuestionable(t, r);
                break;
            case CommentStart:
                handleCommentStart(t, r);
                break;
            case CommentStartDash:
                handleCommentStartDash(t, r);
                break;
            case Comment:
                handleComment(t, r);
                break;
            case CommentEndDash:
                handleCommentEndDash(t, r);
                break;
            case CommentEnd:
                handleCommentEnd(t, r);
                break;
            case CommentEndBang:
                handleCommentEndBang(t, r);
                break;
            case Doctype:
                handleDoctype(t, r);
                break;
            case BeforeDoctypeName:
                handleBeforeDoctypeName(t, r);
                break;
            case DoctypeName:
                handleDoctypeName(t, r);
                break;
            case AfterDoctypeName:
                handleAfterDoctypeName(t, r);
                break;
            case BetweenDoctypePublicAndSystemIdentifiers:
                handleBetweenDoctypePublicAndSystemIdentifiers(t, r);
                break;
            case AfterDoctypePublicKeyword:
                handleAfterDoctypePublicKeyword(t, r);
                break;
            case BeforeDoctypePublicIdentifier:
                handleBeforeDoctypePublicIdentifier(t, r);
                break;
            case DoctypePublicIdentifier_doubleQuoted:
                handleDoctypePublicIdentifier_doubleQuoted(t, r);
                break;
            case Do