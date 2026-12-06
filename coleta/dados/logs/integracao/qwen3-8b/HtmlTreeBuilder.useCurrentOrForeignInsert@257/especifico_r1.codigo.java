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
    // ... (rest of the class remains unchanged)

    /**
     * Refactored method with extracted functions, decomposed conditionals, and guarded clauses.
     */
    public boolean useCurrentOrForeignInsert(Token token) {
        return checkStackEmpty(token)
                || checkHtmlNamespace(token)
                || checkMathmlTextIntegration(token)
                || checkMathmlAnnotationXml(token)
                || checkHtmlIntegration(token)
                || checkEofToken(token);
    }

    private boolean checkStackEmpty(Token token) {
        return stack.isEmpty();
    }

    private boolean checkHtmlNamespace(Token token) {
        Element el = adjustedCurrentElement();
        return NamespaceHtml.equals(el.tag().namespace());
    }

    private boolean checkMathmlTextIntegration(Token token) {
        Element el = adjustedCurrentElement();
        return isMathmlTextIntegration(el) && (token.isStartTag() && !isExcludedMathmlTag(token) || token.isCharacter());
    }

    private boolean checkMathmlAnnotationXml(Token token) {
        Element el = adjustedCurrentElement();
        return Parser.NamespaceMathml.equals(el.tag().namespace())
                && el.nameIs("annotation-xml")
                && token.isStartTag()
                && "svg".equals(token.asStartTag().normalName);
    }

    private boolean checkHtmlIntegration(Token token) {
        Element el = adjustedCurrentElement();
        return isHtmlIntegration(el) && (token.isStartTag() || token.isCharacter());
    }

    private boolean checkEofToken(Token token) {
        return token.isEOF();
    }

    private boolean isExcludedMathmlTag(Token token) {
        String name = token.asStartTag().normalName();
        return "mglyph".equals(name) || "malignmark".equals(name);
    }

    // ... (rest of the class remains unchanged)
}