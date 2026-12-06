package org.jsoup.parser;

import org.jsoup.helper.Validate;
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
    // ... rest of the class remains unchanged ...

    void trackNodePosition(Node node, boolean isStart) {
        if (!trackSourceRange) return;
        if (isStart && node.sourceRange().isTracked()) return;
        if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked()) return;

        Token token = currentToken;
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

    private void trackNodePositionIfNotTracked(Node node, boolean isStart) {
        if (!trackSourceRange) return;
        if (isStart && node.sourceRange().isTracked()) return;
        if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked()) return;

        Token token = currentToken;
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

    private void handleNodePositionTracking(Node node, boolean isStart) {
        if (!trackSourceRange) return;
        if (isStart && node.sourceRange().isTracked()) return;
        if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked()) return;

        Token token = currentToken;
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

    private void updateNodePositionRange(Node node, boolean isStart) {
        if (!trackSourceRange) return;
        if (isStart && node.sourceRange().isTracked()) return;
        if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked()) return;

        Token token = currentToken;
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

    private void trackNodePositionWithGuard(Node node, boolean isStart) {
        if (!trackSourceRange) return;
        if (isStart && node.sourceRange().isTracked()) return;
        if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked()) return;

        Token token = currentToken;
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
}