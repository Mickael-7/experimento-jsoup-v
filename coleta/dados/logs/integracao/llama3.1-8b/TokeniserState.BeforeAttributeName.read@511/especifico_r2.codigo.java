// TokeniserState
enum TokeniserState {
    // ... (rest of the enum remains the same)

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBeforeAttributeName(t, r, this);
        }
    },
    AttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeName(t, r, this);
        }
    },
    AfterAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterAttributeName(t, r, this);
        }
    },
    BeforeAttributeValue {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBeforeAttributeValue(t, r, this);
        }
    },
    AttributeValue_doubleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValueDoubleQuoted(t, r, this);
        }
    },
    AttributeValue_singleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValueSingleQuoted(t, r, this);
        }
    },
    AttributeValue_unquoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValueUnquoted(t, r, this);
        }
    },
    AfterAttributeValue_quoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterAttributeValueQuoted(t, r, this);
        }
    },
    SelfClosingStartTag {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readSelfClosingStartTag(t, r, this);
        }
    },
    BogusComment {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBogusComment(t, r, this);
        }
    },
    MarkupDeclarationOpen { // from <!
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readMarkupDeclarationOpen(t, r, this);
        }
    },
    ProcessingInstructionOpen {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readProcessingInstructionOpen(t, r, this);
        }
    },
    ProcessingInstructionTarget {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readProcessingInstructionTarget(t, r, this);
        }
    },
    AfterProcessingInstructionTarget {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterProcessingInstructionTarget(t, r, this);
        }
    },
    ProcessingInstructionData {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readProcessingInstructionData(t, r, this);
        }
    },
    ProcessingInstructionQuestionable {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readProcessingInstructionQuestionable(t, r, this);
        }
    },
    CommentStart {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCommentStart(t, r, this);
        }
    },
    CommentStartDash {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCommentStartDash(t, r, this);
        }
    },
    Comment {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readComment(t, r, this);
        }
    },
    CommentEnd {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCommentEnd(t, r, this);
        }
    },
    CommentEndBang {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCommentEndBang(t, r, this);
        }
    },
    Doctype {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctype(t, r, this);
        }
    },
    BeforeDoctypeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBeforeDoctypeName(t, r, this);
        }
    },
    DoctypeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctypeName(t, r, this);
        }
    },
    AfterDoctypeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterDoctypeName(t, r, this);
        }
    },
    AfterDoctypePublicKeyword {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterDoctypePublicKeyword(t, r, this);
        }
    },
    AfterDoctypePublicIdentifier {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterDoctypePublicIdentifier(t, r, this);
        }
    },
    BetweenDoctypePublicAndSystemIdentifiers {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBetweenDoctypePublicAndSystemIdentifiers(t, r, this);
        }
    },
    AfterDoctypeSystemKeyword {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterDoctypeSystemKeyword(t, r, this);
        }
    },
    BeforeDoctypeSystemIdentifier {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBeforeDoctypeSystemIdentifier(t, r, this);
        }
    },
    DoctypeSystemIdentifier_doubleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctypeSystemIdentifierDoubleQuoted(t, r, this);
        }
    },
    DoctypeSystemIdentifier_singleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctypeSystemIdentifierSingleQuoted(t, r, this);
        }
    },
    AfterDoctypeSystemIdentifier {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterDoctypeSystemIdentifier(t, r, this);
        }
    },
    BogusDoctype {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBogusDoctype(t, r, this);
        }
    },
    DoctypeInternalSubset {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctypeInternalSubset(t, r, this);
        }
    },
    CdataSection {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCdataSection(t, r, this);
        }
    };
}

class Tokeniser {
    // ... (rest of the class remains the same)

    private void readBeforeAttributeName(Tokeniser t, CharacterReader r, TokeniserState current) {
        readBeforeAttributeNameImpl(t, r, current);
    }

    private void readAttributeName(Tokeniser t, CharacterReader r, TokeniserState current) {
        readAttributeNameImpl(t, r, current);
    }

    private void readAfterAttributeName(Tokeniser t, CharacterReader r, TokeniserState current) {
        readAfterAttributeNameImpl(t, r, current);
    }

    private void readBeforeAttributeValue(Tokeniser t, CharacterReader r, TokeniserState current) {
        readBeforeAttributeValueImpl(t, r, current);
    }

    private void readAttributeValueDoubleQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
        readAttributeValueDoubleQuotedImpl(t, r, current);
    }

    private void readAttributeValueSingleQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
        readAttributeValueSingleQuotedImpl(t, r, current);
    }

    private void readAttributeValueUnquoted(Tokeniser t, CharacterReader r, TokeniserState current) {
        readAttributeValueUnquotedImpl(t, r, current);
    }

    private void readAfterAttributeValueQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
        readAfterAttributeValueQuotedImpl(t, r, current);
    }

    private void readSelfClosingStartTag(Tokeniser t, CharacterReader r, TokeniserState current) {
        readSelfClosingStartTagImpl(t, r, current);
    }

    private void readBogusComment(Tokeniser t, CharacterReader r, TokeniserState current) {
        readBogusCommentImpl(t, r, current);
    }

    private void readMarkupDeclarationOpen(Tokeniser t, CharacterReader r, TokeniserState current) {
        readMarkupDeclarationOpenImpl(t, r, current);
    }

    private void readProcessingInstructionOpen(Tokeniser t, CharacterReader r, TokeniserState current) {
        readProcessingInstructionOpenImpl(t, r, current);
    }

    private void readProcessingInstructionTarget(Tokeniser t, CharacterReader r, TokeniserState current) {
        readProcessingInstructionTargetImpl(t, r, current);
    }

    private void readAfterProcessingInstructionTarget(Tokeniser t, CharacterReader r, TokeniserState current) {
        readAfterProcessingInstructionTargetImpl(t, r, current);
    }

    private void readProcessingInstructionData(Tokeniser t, CharacterReader r, TokeniserState current) {
        readProcessingInstructionDataImpl(t, r, current);
    }

    private void readProcessingInstructionQuestionable(Tokeniser t, CharacterReader r, TokeniserState current) {
        readProcessingInstructionQuestionableImpl(t, r, current);
    }

    private void readCommentStart(Tokeniser t, CharacterReader r, TokeniserState current) {
        readCommentStartImpl(t, r, current);
    }

    private void readCommentStartDash(Tokeniser t, CharacterReader r, TokeniserState current) {
        readCommentStartDashImpl(t, r, current);
    }

    private void readComment(Tokeniser t, CharacterReader r, TokeniserState current) {
        readComment