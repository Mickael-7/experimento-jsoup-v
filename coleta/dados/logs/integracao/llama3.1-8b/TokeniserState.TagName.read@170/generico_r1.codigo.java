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
    // ...

    private static final char replacementChar = Tokeniser.replacementChar;
    private static final String replacementStr = String.valueOf(Tokeniser.replacementChar);
    private static final char eof = CharacterReader.EOF;

    // ...

    private static void readCharRef(Tokeniser t, TokeniserState advance) {
        // ...
    }

    private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
        // ...
    }

    private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
        // ...
    }

    private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        // ...
    }

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        // ...
    }

    private static boolean isProcessingInstructionWhitespace(Tokeniser tokeniser, char c) {
        // ...
    }

    private static boolean isHtmlProcessingInstructionTarget(char c) {
        // ...
    }

    private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        // ...
    }
}

public class TagName {
    public void read(Tokeniser tokeniser, CharacterReader reader) {
        TokeniserState state = tokeniser.state;
        if (state == null) {
            tokeniser.state = TokeniserState.Data;
        }

        while (true) {
            state.read(tokeniser, reader);
            if (tokeniser.error) {
                break;
            }
            if (tokeniser.eof) {
                break;
            }
            if (tokeniser.tagPending != null) {
                tokeniser.tagPending.emit();
            }
            if (tokeniser.commentPending != null) {
                tokeniser.commentPending.emit();
            }
            if (tokeniser.doctypePending != null) {
                tokeniser.doctypePending.emit();
            }
            if (tokeniser.piPending != null) {
                tokeniser.piPending.emit();
            }
            if (tokeniser.dataBuffer != null) {
                tokeniser.dataBuffer.emit();
            }
            if (tokeniser.bogusCommentPending != null) {
                tokeniser.bogusCommentPending.emit();
            }
            if (tokeniser.tempBuffer != null) {
                tokeniser.tempBuffer.emit();
            }
            if (tokeniser.attributeBuffer != null) {
                tokeniser.attributeBuffer.emit();
            }
            if (tokeniser.xmlDeclPending != null) {
                tokeniser.xmlDeclPending.emit();
            }
            if (tokeniser.cdataPending != null) {
                tokeniser.cdataPending.emit();
            }
            if (tokeniser.htmlCommentPending != null) {
                tokeniser.htmlCommentPending.emit();
            }
            if (tokeniser.bogusComment != null) {
                tokeniser.bogusComment.emit();
            }
            if (tokeniser.pi != null) {
                tokeniser.pi.emit();
            }
            if (tokeniser.doctype != null) {
                tokeniser.doctype.emit();
            }
            if (tokeniser.tag != null) {
                tokeniser.tag.emit();
            }
            if (tokeniser.tagPending == null && tokeniser.commentPending == null && tokeniser.doctypePending == null && tokeniser.piPending == null && tokeniser.dataBuffer == null && tokeniser.bogusCommentPending == null && tokeniser.tempBuffer == null && tokeniser.attributeBuffer == null && tokeniser.xmlDeclPending == null && tokeniser.cdataPending == null && tokeniser.htmlCommentPending == null && tokeniser.bogusComment == null && tokeniser.pi == null && tokeniser.doctype == null && tokeniser.tag == null) {
                tokeniser.state = null;
                break;
            }
        }
    }
}

public class Tokeniser {
    private TagName tagName;

    public void read(TagName tagName, CharacterReader reader) {
        this.tagName = tagName;
        tagName.read(this, reader);
    }
}