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

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.Headings;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.InTableFoster;
import static org.jsoup.parser.HtmlTreeBuilderState.ForeignContent;
import static org.jsoup.parser.Parser.*;

public class HtmlTreeBuilder extends TreeBuilder {
    // ... (other fields and methods remain unchanged)

    /**
     * Refactored method with extracted functions, decomposed conditionals, and guard clauses.
     */
    public boolean useCurrentOrForeignInsert(Token token) {
        return checkStackEmpty(token)
                || isHtmlNamespace(token)
                || isMathmlTextIntegration(token)
                || isHtmlIntegration(token)
                || isEndOfFile(token);
    }

    private boolean checkStackEmpty(Token token) {
        return stack.isEmpty();
    }

    private boolean isHtmlNamespace(Token token) {
        Element el = adjustedCurrentElement();
        return NamespaceHtml.equals(el.tag().namespace());
    }

    private boolean isMathmlTextIntegration(Token token) {
        Element el = adjustedCurrentElement();
        return isMathmlTextIntegration(el) && (token.isStartTag() && !isExcludedMathmlTag(token.asStartTag())
                || token.isCharacter());
    }

    private boolean isExcludedMathmlTag(Token.StartTag startTag) {
        String name = startTag.normalName();
        return "mglyph".equals(name) || "malignmark".equals(name);
    }

    private boolean isHtmlIntegration(Token token) {
        Element el = adjustedCurrentElement();
        return isHtmlIntegration(el) && (token.isStartTag() || token.isCharacter());
    }

    private boolean isEndOfFile(Token token) {
        return token.isEOF();
    }

    static boolean isMathmlTextIntegration(Element el) {
        return Parser.NamespaceMathml.equals(el.tag().namespace())
                && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration);
    }

    static boolean isHtmlEl(Element el) {
        return NamespaceHtml.equals(el.tag().namespace());
    }

    static boolean isHtmlEl(Element el, String normalName) {
        return isHtmlEl(el) && el.normalName().equals(normalName);
    }

    static boolean isHtmlEl(Element el, String[] normalNames) {
        return isHtmlEl(el) && inSorted(el.normalName(), normalNames);
    }

    static boolean isHtmlIntegration(Element el) {
        if (Parser.NamespaceMathml.equals(el.tag().namespace())
                && el.nameIs("annotation-xml")) {
            String encoding = Normalizer.asciiLowerCase(el.attr("encoding"));
            return encoding.equals("text/html") || encoding.equals("application/xhtml+xml");
        }
        return Parser.NamespaceSvg.equals(el.tag().namespace())
                && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
    }
}