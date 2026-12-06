// Nova classe para lidar com o tokenizador
class TokeniserStateReader {
    private Tokeniser t;
    private CharacterReader r;

    public TokeniserStateReader(Tokeniser t, CharacterReader r) {
        this.t = t;
        this.r = r;
    }

    public void read() {
        TokeniserState state = t.state;
        state.read(t, r);
    }

    // Novos métodos para lidar com os estados do tokenizador
    public void handleDataEndTag() {
        handleDataEndTag(t, r, t.state);
    }

    public void readCharRef() {
        readCharRef(t, t.state);
    }

    public void readRawData() {
        readRawData(t, r, t.state, t.state);
    }

    public void handleDataDoubleEscapeTag() {
        handleDataDoubleEscapeTag(t, r, t.state, t.state);
    }

    public void readDoctypeInternalSubset() {
        readDoctypeInternalSubset(t, r, t.state);
    }

    public void readEndTag() {
        readEndTag(t, r, t.state, t.state);
    }

    public void isProcessingInstructionWhitespace() {
        isProcessingInstructionWhitespace(t, r.current());
    }

    public void isHtmlProcessingInstructionTarget() {
        isHtmlProcessingInstructionTarget(r.current());
    }

    public void readDoctypeInternalSubsetImpl() {
        readDoctypeInternalSubsetImpl(t, r, t.state);
    }

    // Impl implementação do método readDoctypeInternalSubsetImpl
    private void readDoctypeInternalSubsetImpl(Tokeniser t, CharacterReader r, TokeniserState current) {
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
}

// Nova classe para lidar com a leitura de caracteres de referência
class CharacterReferenceReader {
    private Tokeniser t;
    private CharacterReader r;

    public CharacterReferenceReader(Tokeniser t, CharacterReader r) {
        this.t = t;
        this.r = r;
    }

    public int[] readCharRef() {
        return t.consumeCharacterReference(null, false, false);
    }

    public int[] readCharRefWithQuote(char quote) {
        return t.consumeCharacterReference(quote, true, false);
    }
}

// Nova classe para lidar com a leitura de dados brutos
class RawDataReader {
    private Tokeniser t;
    private CharacterReader r;

    public RawDataReader(Tokeniser t, CharacterReader r) {
        this.t = t;
        this.r = r;
    }

    public String readRawData() {
        return r.consumeRawData();
    }
}

// Nova classe para lidar com a leitura de dados de escape duplo
class DoubleEscapeDataReader {
    private Tokeniser t;
    private CharacterReader r;

    public DoubleEscapeDataReader(Tokeniser t, CharacterReader r) {
        this.t = t;
        this.r = r;
    }

    public void readDoubleEscapeData() {
        handleDataDoubleEscapeTag(t, r, t.state, t.state);
    }
}

// Nova classe para lidar com a leitura de dados de escape simples
class SimpleEscapeDataReader {
    private Tokeniser t;
    private CharacterReader r;

    public SimpleEscapeDataReader(Tokeniser t, CharacterReader r) {
        this.t = t;
        this.r = r;
    }

    public void readSimpleEscapeData() {
        readCharRef(t, t.state);
    }
}

// Nova classe para lidar com a leitura de dados de comentário
class CommentDataReader {
    private Tokeniser t;
    private CharacterReader r;

    public CommentDataReader(Tokeniser t, CharacterReader r) {
        this.t = t;
        this.r = r;
    }

    public void readCommentData() {
        t.commentPending.append(r.consumeToAny('-', nullChar));
    }
}

// Nova classe para lidar com a leitura de dados de processamento de instrução
class ProcessingInstructionDataReader {
    private Tokeniser t;
    private CharacterReader r;

    public ProcessingInstructionDataReader(Tokeniser t, CharacterReader r) {
        this.t = t;
        this.r = r;
    }

    public void readProcessingInstructionData() {
        char c = r.current();
        if (c == '?') {
            r.advance();
            t.transition(ProcessingInstructionQuestionable);
        } else if (t.syntax != xml && c == '>') {
            r.advance();
            t.transition(Data);
            t.emitPiPending();
        } else if (r.isEmpty()) {
            t.eofError(t.state);
            t.emit(new Token.EOF());
        } else {
            t.piPending.append(r.consume());
        }
    }
}

// Nova classe para lidar com a leitura de dados de processamento de instrução questionável
class ProcessingInstructionQuestionableDataReader {
    private Tokeniser t;
    private CharacterReader r;

    public ProcessingInstructionQuestionableDataReader(Tokeniser t, CharacterReader r) {
        this.t = t;
        this.r = r;
    }

    public void readProcessingInstructionQuestionableData() {
        if (r.matches('>')) {
            r.advance();
            t.transition(Data);
            t.emitPiPending();
        } else if (r.isEmpty()) {
            t.eofError(t.state);
            t.emit(new Token.EOF());
        } else {
            t.piPending.append('?');
            t.transition(ProcessingInstructionData);
        }
    }
}

// Método read refatorado
@Override
void read(Tokeniser t, CharacterReader r) {
    TokeniserStateReader reader = new TokeniserStateReader(t, r);
    reader.read();
}