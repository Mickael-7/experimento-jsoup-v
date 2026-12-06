package org.jsoup.parser;

import org.jsoup.helper.Validate;
import org.jsoup.internal.LineMap;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.select.NodeVisitor;
import org.jspecify.annotations.Nullable;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.jsoup.parser.Parser.NamespaceHtml;

abstract class TreeBuilder {
    // ... (other fields and methods remain unchanged)

    void trackNodePosition(Node node, boolean isStart) {
        if (!trackSourceRange) return;
        if (isStart && node.sourceRange().isTracked()) return;
        if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked()) return;

        final Token token = currentToken;
        int startPos = token.startPos();
        int endPos = token.endPos();

        if (node instanceof Element) {
            Element el = (Element) node;
            if (token.isEOF()) {
                startPos = endPos = reader.pos();
            } else if (isStart) {
                if (!token.isStartTag() || !el.normalName().equals(token.asStartTag().normalName)) {
                    endPos = startPos;
                }
            } else {
                if (!el.tag().isEmpty() && !el.tag().isSelfClosing()) {
                    if (!token.isEndTag() || !el.normalName().equals(token.asEndTag().normalName)) {
                        endPos = startPos;
                    }
                }
            }
        }

        if (isStart) {
            NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
        } else if (node instanceof Element) {
            NodeInternals.endSourceRange((Element) node, lineMap(), startPos, endPos);
        }
    }

    private void trackNodePositionStart(Node node, int startPos, int endPos) {
        if (!trackSourceRange) return;
        if (node.sourceRange().isTracked()) return;

        NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
    }

    private void trackNodePositionEnd(Node node, int startPos, int endPos) {
        if (!trackSourceRange) return;
        if (node instanceof Element && ((Element) node).endSourceRange().isTracked()) return;

        if (node instanceof Element) {
            NodeInternals.endSourceRange((Element) node, lineMap(), startPos, endPos);
        }
    }

    private boolean isStartTagMatching(Node node, Token token) {
        if (!(node instanceof Element)) return false;
        Element el = (Element) node;
        return token.isStartTag() && el.normalName().equals(token.asStartTag().normalName);
    }

    private boolean isEndTagMatching(Node node, Token token) {
        if (!(node instanceof Element)) return false;
        Element el = (Element) node;
        return token.isEndTag() && el.normalName().equals(token.asEndTag().normalName);
    }

    private void updateEndPos(Node node, Token token, int startPos) {
        if (node instanceof Element) {
            Element el = (Element) node;
            if (!el.tag().isEmpty() && !el.tag().isSelfClosing()) {
                if (!isEndTagMatching(node, token)) {
                    token.endPos(startPos);
                }
            }
        }
    }
}