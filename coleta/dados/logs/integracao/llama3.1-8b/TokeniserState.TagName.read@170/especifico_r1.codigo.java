private static final String DATA_TAG = "data";
private static final String DATA_WHITESPACE_TAG = "data-whitespace";
private static final String CHARACTER_REFERENCE_IN_DATA_TAG = "character-reference-in-data";
private static final String RCDATA_TAG = "rcdata";
private static final String CHARACTER_REFERENCE_IN_RCDATA_TAG = "character-reference-in-rcdata";
private static final String RAWTEXT_TAG = "rawtext";
private static final String SCRIPT_DATA_TAG = "script-data";
private static final String PLAINTEXT_TAG = "plaintext";
private static final String TAG_OPEN_TAG = "tag-open";
private static final String END_TAG_OPEN_TAG = "end-tag-open";
private static final String TAG_NAME_TAG = "tag-name";
private static final String RCDATA_LESSTHAN_SIGN_TAG = "rcdata-lessthan-sign";
private static final String RCDATA_END_TAG_OPEN_TAG = "rcredo-end-tag-open";
private static final String RCDATA_END_TAG_NAME_TAG = "rcredo-end-tag-name";
private static final String RAWTEXT_LESSTHAN_SIGN_TAG = "rawtext-lessthan-sign";
private static final String RAWTEXT_END_TAG_OPEN_TAG = "rawtext-end-tag-open";
private static final String RAWTEXT_END_TAG_NAME_TAG = "rawtext-end-tag-name";
private static final String SCRIPT_DATA_LESSTHAN_SIGN_TAG = "script-data-lessthan-sign";
private static final String SCRIPT_DATA_END_TAG_OPEN_TAG = "script-data-end-tag-open";
private static final String SCRIPT_DATA_END_TAG_NAME_TAG = "script-data-end-tag-name";
private static final String SCRIPT_DATA_ESCAPE_START_TAG = "script-data-escape-start";
private static final String SCRIPT_DATA_ESCAPE_START_DASH_TAG = "script-data-escape-start-dash";
private static final String SCRIPT_DATA_ESCAPED_TAG = "script-data-escaped";
private static final String SCRIPT_DATA_ESCAPED_DASH_TAG = "script-data-escaped-dash";
private static final String SCRIPT_DATA_ESCAPED_DASH_DASH_TAG = "script-data-escaped-dash-dash";
private static final String SCRIPT_DATA_ESCAPED_LESSTHAN_SIGN_TAG = "script-data-escaped-lessthan-sign";
private static final String SCRIPT_DATA_DOUBLE_ESCAPE_START_TAG = "script-data-double-escape-start";
private static final String SCRIPT_DATA_DOUBLE_ESCAPED_TAG = "script-data-double-escaped";
private static final String SCRIPT_DATA_DOUBLE_ESCAPED_DASH_TAG = "script-data-double-escaped-dash";
private static final String SCRIPT_DATA_DOUBLE_ESCAPED_DASH_DASH_TAG = "script-data-double-escaped-dash-dash";
private static final String SCRIPT_DATA_DOUBLE_ESCAPED_LESSTHAN_SIGN_TAG = "script-data-double-escaped-lessthan-sign";
private static final String SCRIPT_DATA_DOUBLE_ESCAPE_END_TAG = "script-data-double-escape-end";
private static final String BEFORE_ATTRIBUTE_NAME_TAG = "before-attribute-name";
private static final String ATTRIBUTE_NAME_TAG = "attribute-name";
private static final String AFTER_ATTRIBUTE_NAME_TAG = "after-attribute-name";
private static final String BEFORE_ATTRIBUTE_VALUE_TAG = "before-attribute-value";
private static final String ATTRIBUTE_VALUE_DOUBLE_QUOTED_TAG = "attribute-value-double-quoted";
private static final String ATTRIBUTE_VALUE_SINGLE_QUOTED_TAG = "attribute-value-single-quoted";
private static final String ATTRIBUTE_VALUE_UNQUOTED_TAG = "attribute-value-unquoted";
private static final String AFTER_ATTRIBUTE_VALUE_QUOTED_TAG = "after-attribute-value-quoted";
private static final String SELF_CLOSING_START_TAG = "self-closing-start-tag";
private static final String BOGUS_COMMENT_TAG = "bogus-comment";
private static final String MARKUP_DECLARATION_OPEN_TAG = "markup-declaration-open";
private static final String PROCESSING_INSTRUCTION_OPEN_TAG = "processing-instruction-open";
private static final String PROCESSING_INSTRUCTION_TARGET_TAG = "processing-instruction-target";
private static final String PROCESSING_INSTRUCTION_DATA_TAG = "processing-instruction-data";
private static final String PROCESSING_INSTRUCTION_QUESTIONABLE_TAG = "processing-instruction-questionable";
private static final String COMMENT_START_TAG = "comment-start";
private static final String COMMENT_START_DASH_TAG = "comment-start-dash";
private static final String COMMENT_TAG = "comment";
private static final String COMMENT_END_TAG = "comment-end";
private static final String COMMENT_END_BANG_TAG = "comment-end-bang";
private static final String DOCTYPE_TAG = "doctype";
private static final String BEFORE_DOCTYPE_NAME_TAG = "before-doctype-name";
private static final String DOCTYPE_NAME_TAG = "doctype-name";
private static final String AFTER_DOCTYPE_NAME_TAG = "after-doctype-name";
private static final String BETWEEN_DOCTYPE_PUBLIC_AND_SYSTEM_IDENTIFIERS_TAG = "between-doctype-public-and-system-identifiers";
private static final String AFTER_DOCTYPE_PUBLIC_KEYWORD_TAG = "after-doctype-public-keyword";
private static final String BEFORE_DOCTYPE_PUBLIC_IDENTIFIER_TAG = "before-doctype-public-identifier";
private static final String DOCTYPE_PUBLIC_IDENTIFIER_DOUBLE_QUOTED_TAG = "doctype-public-identifier-double-quoted";
private static final String DOCTYPE_PUBLIC_IDENTIFIER_SINGLE_QUOTED_TAG = "doctype-public-identifier-single-quoted";
private static final String AFTER_DOCTYPE_PUBLIC_IDENTIFIER_TAG = "after-doctype-public-identifier";
private static final String BEFORE_DOCTYPE_SYSTEM_IDENTIFIER_TAG = "before-doctype-system-identifier";
private static final String DOCTYPE_SYSTEM_IDENTIFIER_DOUBLE_QUOTED_TAG = "doctype-system-identifier-double-quoted";
private static final String DOCTYPE_SYSTEM_IDENTIFIER_SINGLE_QUOTED_TAG = "doctype-system-identifier-single-quoted";
private static final String AFTER_DOCTYPE_SYSTEM_IDENTIFIER_TAG = "after-doctype-system-identifier";
private static final String BOGUS_DOCTYPE_TAG = "bogus-doctype";
private static final String DOCTYPE_INTERNAL_SUBSET_TAG = "doctype-internal-subset";
private static final String CDATA_SECTION_TAG = "cdata-section";

public enum TokeniserState {
    DATA {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            switch (r.current()) {
                case '&':
                    t.advanceTransition(CHARACTER_REFERENCE_IN_DATA_TAG);
                    break;
                case '<':
                    t.advanceTransition(TAG_OPEN_TAG);
                    break;
                case nullChar:
                    t.error(this);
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
    DATA_WHITESPACE {
        @Override
        void read(Tokeniser t, CharacterReader r) {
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
                t.transition(DATA);
                // splitting before a null could leave a stray space before a later frameset
                if (c != nullChar && t.charPending.data.hasData()) t.emitCharacters();
            }
        }
    },
    CHARACTER_REFERENCE_IN_DATA {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, DATA);
        }
    },
    RCDATA {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            switch (r.current()) {
                case '&':
                    t.advanceTransition(CHARACTER_REFERENCE_IN_RCDATA_TAG);
                    break;
                case '<':
                    t.advanceTransition(RCDATA_LESSTHAN_SIGN_TAG);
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
    },
    CHARACTER_REFERENCE_IN_RCDATA {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, RCDATA);
        }
    },
    RAWTEXT {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, this, RAWTEXT_LESSTHAN_SIGN_TAG);
        }
    },
    SCRIPT_DATA {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, this, SCRIPT_DATA_LESSTHAN_SIGN_TAG);
        }
    },
    PLAINTEXT {
        @Override
        void read(Tokeniser t, CharacterReader r) {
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
    },
    TAG_OPEN {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            switch (r.current()) {
                case '!':
                    t.advanceTransition(MARKUP_DECLARATION_OPEN_TAG);
                    break;
                case '/':
                    t.advanceTransition(END_TAG_OPEN_TAG);
                    break;
                case '?':
                    t.advanceTransition(PROCESSING_INSTRUCTION_OPEN_TAG);
                    break;
                default:
                    if (r.matchesAsciiAlpha()) {
                        t.createTagPending(true);
                        t.transition(TAG_NAME_TAG);
                    } else {
                        t.error(this);
                        t.emit('<');