package org.jsoup.parser;

import org.jsoup.helper.Validate;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Entities;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

import static org.jsoup.internal.Normalizer.asciiLowerCase;

final class Tokeniser {
    static final char replacementChar = '\uFFFD'; // replaces null character
    private static final char[] notCharRefCharsSorted = new char[]{'\t', '\n', '\r', '\f', ' ', '<', '&'};

    static final int win1252ExtensionsStart = 0x80;
    static final int[] win1252Extensions = new int[] {
            0x20AC, 0x0081, 0x201A, 0x0192, 0x201E, 0x2026, 0x2020, 0x2021,
            0x02C6, 0x2030, 0x0160, 0x2039, 0x0152, 0x008D, 0x017D, 0x008F,
            0x0090, 0x2018, 0x2019, 0x201C, 0x201D, 0x2022, 0x2013, 0x2014,
            0x02DC, 0x2122, 0x0161, 0x203A, 0x0153, 0x009D, 0x017E, 0x0178,
    };

    static {
        Arrays.sort(notCharRefCharsSorted);
    }

    private final CharacterReader reader;
    private final ParseErrorList errors;
    private final TreeBuilder treeBuilder;

    private TokeniserState state = TokeniserState.Data;
    @Nullable private Token emitPending = null;
    boolean attributeFragment;
    final TokenData dataBuffer = new TokenData();
    final Document.OutputSettings.Syntax syntax;
    final Token.StartTag startPending;
    final Token.EndTag endPending;
    Token.Tag tagPending;
    final Token.Character charPending = new Token.Character();
    final Token.Doctype doctypePending = new Token.Doctype();
    final Token.Comment commentPending = new Token.Comment();
    final Token.PI piPending = new Token.PI();
    final Token.XmlDecl xmlDeclPending;
    @Nullable private String lastStartTag;

    private int markupStartPos, charStartPos = 0;

    Tokeniser(TreeBuilder treeBuilder) {
        this.treeBuilder = treeBuilder;
        syntax = treeBuilder instanceof XmlTreeBuilder ? Document.OutputSettings.Syntax.xml : Document.OutputSettings.Syntax.html;
        tagPending = startPending = new Token.StartTag(treeBuilder);
        endPending = new Token.EndTag(treeBuilder);
        xmlDeclPending = new Token.XmlDecl(treeBuilder);
        this.reader = treeBuilder.reader;
        this.errors = treeBuilder.parser.getErrors();
    }

    Token read() {
        while (emitPending == null) {
            state.read(this, reader);
        }

        Token token = emitPending;
        if (token != charPending && charPending.data.hasData()) return charPending;

        emitPending = null;
        return token;
    }

    Token readWhitespace() {
        if (state == TokeniserState.Data && emitPending == null)
            transition(TokeniserState.DataWhitespace);
        return read();
    }

    void ignoreLeadingLf() {
        if (reader.matches('\r') || reader.matches('\n')) {
            if (reader.consume() == '\r') reader.matchConsume("\n");
        } else if (reader.matches('&')) {
            int[] ref = peekCharacterReference();
            if (ref != null && ref.length == 1 && ref[0] == '\n') {
                reader.advance();
                consumeCharacterReference(null, false, false);
            }
        }
        charStartPos = reader.pos();
    }

    private int[] peekCharacterReference() {
        reader.mark();
        try {
            reader.advance();
            return consumeCharacterReference(null, false, true);
        } finally {
            reader.rewindToMark();
        }
    }

    boolean isWhitespaceReference() {
        int[] ref = peekCharacterReference();
        if (ref == null) return false;
        for (int cp : ref) {
            if (!StringUtil.isWhitespace(cp)) return false;
        }
        return true;
    }

    void emitCharacters() {
        emitPending = charPending;
        charStartPos = charPending.endPos();
    }

    void emit(Token token) {
        Validate.isTrue(emitPending == null);
        emitPending = token;
        token.startPos(markupStartPos);
        token.endPos(reader.pos());
        charStartPos = reader.pos();

        if (token.type == Token.TokenType.StartTag) {
            Token.StartTag startTag = (Token.StartTag) token;
            lastStartTag = startTag.normalName();
        } else if (token.type == Token.TokenType.EndTag) {
            Token.EndTag endTag = (Token.EndTag) token;
            if (endTag.hasAttributes())
                error("Attributes incorrectly present on end tag [/%s]", endTag.normalName());
        }
    }

    void emit(final String str) {
        if (str.isEmpty()) return;
        charPending.data.append(str);
        charPending.startPos(charStartPos);
        charPending.endPos(reader.pos());
    }

    void emit(char c) {
        charPending.data.append(c);
        if (c == TokeniserState.nullChar) charPending.hasNull = true;
        charPending.startPos(charStartPos);
        charPending.endPos(reader.pos());
    }

    void emit(int[] codepoints) {
        if (codepoints[0] == 0) charPending.hasNull = true;
        emit(new String(codepoints, 0, codepoints.length));
    }

    void transition(TokeniserState newState) {
        if (newState == TokeniserState.TagOpen)
            markupStartPos = reader.pos();
        this.state = newState;
    }

    void advanceTransition(TokeniserState newState) {
        transition(newState);
        reader.advance();
    }

    final private int[] codepointHolder = new int[1];
    final private int[] multipointHolder = new int[2];

    int[] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
        if (reader.isEmpty()) return null;
        if (additionalAllowedCharacter != null && additionalAllowedCharacter == reader.current()) return null;
        if (reader.matchesAnySorted(notCharRefCharsSorted)) return null;

        final int[] codeRef = codepointHolder;
        if (!peek) reader.mark();
        if (reader.matchConsume("#")) {
            boolean isHexMode = reader.matchConsumeIgnoreCase("X");
            String numRef = isHexMode ? reader.consumeHexSequence() : reader.consumeDigitSequence();
            if (numRef.isEmpty()) {
                characterReferenceError(!peek, "numeric reference with no numerals");
                rewindReference(peek);
                return null;
            }

            if (!peek) reader.unmark();
            if (!reader.matchConsume(";")) {
                characterReferenceError(!peek, "missing semicolon on [&#%s]", numRef);
                rewindReference(peek);
                return null;
            }

            int charval = -1;
            try {
                int base = isHexMode ? 16 : 10;
                charval = Integer.valueOf(numRef, base);
            } catch (NumberFormatException ignored) {
            }

            if (charval == -1 || charval > 0x10FFFF || (charval == 0 && syntax == Document.OutputSettings.Syntax.html)) {
                characterReferenceError(!peek, "character [%s] outside of valid range", charval);
                codeRef[0] = replacementChar;
            } else {
                if (charval >= win1252ExtensionsStart && charval < win1252ExtensionsStart + win1252Extensions.length) {
                    characterReferenceError(!peek, "character [%s] is not a valid unicode code point", charval);
                    charval = win1252Extensions[charval - win1252ExtensionsStart];
                }

                codeRef[0] = charval;
            }
            return codeRef;
        } else {
            String nameRef = reader.consumeLetterThenDigitSequence();
            boolean looksLegit = reader.matches(';');
            boolean found = (Entities.isBaseNamedEntity(nameRef) || (Entities.isNamedEntity(nameRef) && looksLegit));

            if (!found) {
                rewindReference(peek);
                if (looksLegit)
                    characterReferenceError(!peek, "invalid named reference [%s]", nameRef);
                if (inAttribute) return null;
                String prefix = Entities.findPrefix(nameRef);
                if (!prefix.isEmpty()) {
                    reader.matchConsume(prefix);
                    nameRef = prefix;
                }
            }

            if (inAttribute && (reader.matchesAsciiAlpha() || reader.matchesDigit() || reader.matches('='))) {
                rewindReference(peek);
                return null;
            }

            if (!peek) reader.unmark();
            if (!reader.matchConsume(";")) {
                characterReferenceError(!peek, "missing semicolon on [&%s]", nameRef);
                rewindReference(peek);
                return null;
            }

            int numChars = Entities.codepointsForName(nameRef, multipointHolder);
            if (numChars == 1) {
                codeRef[0] = multipointHolder[0];
                return codeRef;
            } else if (numChars == 2) {
                return multipointHolder;
            } else {
                Validate.fail("Unexpected characters returned for " + nameRef);
                return multipointHolder;
            }
        }
    }

    private void rewindReference(boolean peek) {
        reader.rewindToMark();
        if (peek) {
            reader.mark();
            reader.advance();
        }
    }

    Token.Tag createTagPending(boolean start) {
        tagPending = start ? startPending.reset() : endPending.reset();
        return tagPending;
    }

    Token.XmlDecl createXmlDeclPending(boolean isDeclaration) {
        Token.XmlDecl decl = xmlDeclPending.reset();
        decl.isDeclaration = isDeclaration;
        tagPending = decl;
        return decl;
    }

    void emitTagPending() {
        if (attributeFragment) {
            if (state != TokeniserState.BeforeAttributeValue)
                error("Unexpected tag closer in attribute input");
            emit(new Token.EOF());
        } else {
            tagPending.finaliseTag();
            emit(tagPending);
        }
    }

    void createCommentPending() {
        commentPending.reset();
    }

    void emitCommentPending() {
        emit(commentPending);
    }

    void createBogusCommentPending() {
        comment