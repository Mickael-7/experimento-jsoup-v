// Renomeou a classe TokeniserState para EstadoTokenizador
enum EstadoTokenizador {
    // ...

    Data {
        @Override
        void read(EstadoTokenizador t, CharacterReader r) {
            // in data state, gather characters until a character reference or tag is found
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
    },
    // ...

    // Refatorou a classe Tokeniser para Tokenizador
    public static class Tokenizador {
        // ...

        public void createXmlDeclPending(boolean isPublic) {
            this.xmlDeclPending = new XmlDecl(isPublic);
        }

        public void createDoctypePending() {
            this.doctypePending = new Doctype();
        }

        public void createPiPending() {
            this.piPending = new Pi();
        }

        public void createCommentPending() {
            this.commentPending = new Comment();
        }

        public void createBogusCommentPending() {
            this.commentPending = new BogusComment();
        }

        public void createTempBuffer() {
            this.tempBuffer = new DataBuffer();
        }

        public void createTagPending(boolean isStartTag) {
            this.tagPending = new Tag(isStartTag);
        }

        public void createXmlDeclPending() {
            this.xmlDeclPending = new XmlDecl(true);
        }

        public void createTagPending() {
            this.tagPending = new Tag(true);
        }

        public void createDoctypePending(boolean forceQuirks) {
            this.doctypePending = new Doctype();
            this.doctypePending.forceQuirks = forceQuirks;
        }

        public void emitTagPending() {
            this.tagPending.emit();
        }

        public void emitDoctypePending() {
            this.doctypePending.emit();
        }

        public void emitPiPending() {
            this.piPending.emit();
        }

        public void emitCommentPending() {
            this.commentPending.emit();
        }

        public void error(EstadoTokenizador estado) {
            this.error(estado.name());
        }

        public void error(String mensagem) {
            // Implementação do erro
        }

        public void eofError(EstadoTokenizador estado) {
            this.error(estado.name());
        }

        public void error(EstadoTokenizador estado, String mensagem) {
            this.error(mensagem);
        }

        public void advanceTransition(EstadoTokenizador estado) {
            this.transition(estado);
        }

        public void transition(EstadoTokenizador estado) {
            this.estado = estado;
        }

        public void emit(String dados) {
            // Implementação do emissor
        }

        public void emitToken(Token token) {
            // Implementação do emissor
        }

        public void emitData(String dados) {
            // Implementação do emissor
        }

        public void emitCharacters() {
            // Implementação do emissor
        }

        public void emitComment(String comentário) {
            // Implementação do emissor
        }

        public void emitPi(String target, String dados) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey, String publicIdentifier, String systemIdentifier) {
            // Implementação do emissor
        }

        public void emitTag(String tagName, boolean selfClosing) {
            // Implementação do emissor
        }

        public void emitEmptyTag(String tagName) {
            // Implementação do emissor
        }

        public void emitXmlDecl(String name, String pubSysKey, String publicIdentifier, String systemIdentifier) {
            // Implementação do emissor
        }

        public void emitXmlDecl(String name, String pubSysKey) {
            // Implementação do emissor
        }

        public void emitXmlDecl(String name) {
            // Implementação do emissor
        }

        public void emitPi(String target) {
            // Implementação do emissor
        }

        public void emitComment(String comentário) {
            // Implementação do emissor
        }

        public void emitCharacters() {
            // Implementação do emissor
        }

        public void emitData(String dados) {
            // Implementação do emissor
        }

        public void emitEmptyTag(String tagName) {
            // Implementação do emissor
        }

        public void emitTag(String tagName, boolean selfClosing) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey, String publicIdentifier, String systemIdentifier) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey) {
            // Implementação do emissor
        }

        public void emitDoctype(String name) {
            // Implementação do emissor
        }

        public void emitPi(String target, String dados) {
            // Implementação do emissor
        }

        public void emitPi(String target) {
            // Implementação do emissor
        }

        public void emitComment(String comentário) {
            // Implementação do emissor
        }

        public void emitCharacters() {
            // Implementação do emissor
        }

        public void emitData(String dados) {
            // Implementação do emissor
        }

        public void emitEmptyTag(String tagName) {
            // Implementação do emissor
        }

        public void emitTag(String tagName, boolean selfClosing) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey, String publicIdentifier, String systemIdentifier) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey) {
            // Implementação do emissor
        }

        public void emitDoctype(String name) {
            // Implementação do emissor
        }

        public void emitPi(String target, String dados) {
            // Implementação do emissor
        }

        public void emitPi(String target) {
            // Implementação do emissor
        }

        public void emitComment(String comentário) {
            // Implementação do emissor
        }

        public void emitCharacters() {
            // Implementação do emissor
        }

        public void emitData(String dados) {
            // Implementação do emissor
        }

        public void emitEmptyTag(String tagName) {
            // Implementação do emissor
        }

        public void emitTag(String tagName, boolean selfClosing) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey, String publicIdentifier, String systemIdentifier) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey) {
            // Implementação do emissor
        }

        public void emitDoctype(String name) {
            // Implementação do emissor
        }

        public void emitPi(String target, String dados) {
            // Implementação do emissor
        }

        public void emitPi(String target) {
            // Implementação do emissor
        }

        public void emitComment(String comentário) {
            // Implementação do emissor
        }

        public void emitCharacters() {
            // Implementação do emissor
        }

        public void emitData(String dados) {
            // Implementação do emissor
        }

        public void emitEmptyTag(String tagName) {
            // Implementação do emissor
        }

        public void emitTag(String tagName, boolean selfClosing) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey, String publicIdentifier, String systemIdentifier) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey) {
            // Implementação do emissor
        }

        public void emitDoctype(String name) {
            // Implementação do emissor
        }

        public void emitPi(String target, String dados) {
            // Implementação do emissor
        }

        public void emitPi(String target) {
            // Implementação do emissor
        }

        public void emitComment(String comentário) {
            // Implementação do emissor
        }

        public void emitCharacters() {
            // Implementação do emissor
        }

        public void emitData(String dados) {
            // Implementação do emissor
        }

        public void emitEmptyTag(String tagName) {
            // Implementação do emissor
        }

        public void emitTag(String tagName, boolean selfClosing) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey, String publicIdentifier, String systemIdentifier) {
            // Implementação do emissor
        }

        public void emitDoctype(String name, String pubSysKey) {
            // Implementação do emissor
        }

        public void emitDoctype(String name) {
            // Implementação do emissor
        }

        public void emitPi(String target, String dados) {
            // Implementação do emissor
        }

        public void emitPi(String target) {
            // Implementação do emissor
        }

        public void emitComment(String comentário) {
            // Implementação do emissor
        }

        public void emitCharacters() {
            // Implementação do emissor
        }

        public void emitData(String dados) {
            // Implementação do emissor