package org.jsoup.parser;

import org.jsoup.helper.Validate;
import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.CDataNode;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.FormElement;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.ProcessingInstruction;
import org.jsoup.nodes.TextNode;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.Headings;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.InTableFoster;
import static org.jsoup.parser.HtmlTreeBuilderState.ForeignContent;
import static org.jsoup.parser.Parser.*;

/**
 * HTML Tree Builder; creates a DOM from Tokens.
 */
public class HtmlTreeBuilder extends TreeBuilder {
    // ... (rest of the class remains the same, only the refactored method is shown)

    /**
     * Refactored method with extracted functions, decomposed conditions, and guard clauses.
     */
    public boolean useCurrentOrForeignInsert(Token token) {
        return checkStackEmpty(token)
                || isHtmlNamespace(token)
                || isMathmlTextIntegration(token)
                || isMathmlAnnotationXml(token)
                || isHtmlIntegration(token)
                || isEofToken(token);
    }

    private boolean checkStackEmpty(Token token) {
        return stack.isEmpty();
    }

    private boolean isHtmlNamespace(Token token) {
        return NamespaceHtml.equals(adjustedCurrentElement().tag().namespace());
    }

    private boolean isMathmlTextIntegration(Token token) {
        return isMathmlTextIntegration(adjustedCurrentElement()) &&
                (token.isStartTag() && !"mglyph".equals(token.asStartTag().normalName())
                        && !"malignmark".equals(token.asStartTag().normalName())
                        || token.isCharacter());
    }

    private boolean isMathmlAnnotationXml(Token token) {
        return Parser.NamespaceMathml.equals(adjustedCurrentElement().tag().namespace())
                && adjustedCurrentElement().nameIs("annotation-xml")
                && token.isStartTag()
                && "svg".equals(token.asStartTag().normalName());
    }

    private boolean isHtmlIntegration(Token token) {
        return isHtmlIntegration(adjustedCurrentElement()) &&
                (token.isStartTag() || token.isCharacter());
    }

    private boolean isEofToken(Token token) {
        return token.isEOF();
    }

    // ... (rest of the class remains the same)
}