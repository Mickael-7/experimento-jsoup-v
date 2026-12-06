package org.jsoup.safety;

import org.jsoup.helper.Validate;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.TextNode;
import org.jsoup.parser.ParseErrorList;
import org.jsoup.parser.Parser;
import org.jsoup.select.NodeVisitor;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

import static org.jsoup.internal.SharedConstants.DummyUri;

public class Cleaner {
    private final Safelist safelist;

    public Cleaner(Safelist safelist) {
        Validate.notNull(safelist);
        this.safelist = safelist;
    }

    public Document clean(Document dirtyDocument) {
        Validate.notNull(dirtyDocument);

        Document clean = Document.createShell(dirtyDocument.baseUri());
        copySafeNodes(dirtyDocument.body(), clean.body());
        clean.outputSettings(dirtyDocument.outputSettings().clone());

        return clean;
    }

    public boolean isValid(Document dirtyDocument) {
        Validate.notNull(dirtyDocument);

        Document clean = Document.createShell(dirtyDocument.baseUri());
        int numDiscarded = copySafeNodes(dirtyDocument.body(), clean.body());
        return numDiscarded == 0
            && dirtyDocument.head().childNodes().isEmpty();
    }

    public boolean isValidBodyHtml(String bodyHtml) {
        String baseUri = (safelist.preserveRelativeLinks()) ? DummyUri : "";
        Document clean = Document.createShell(baseUri);
        Document dirty = Document.createShell(baseUri);
        ParseErrorList errorList = ParseErrorList.tracking(1);
        List<Node> nodes = Parser.parseFragment(bodyHtml, dirty.body(), baseUri, errorList);
        dirty.body().insertChildren(0, nodes);
        int numDiscarded = copySafeNodes(dirty.body(), clean.body());
        return numDiscarded == 0 && errorList.isEmpty();
    }

    private int copySafeNodes(Element source, Element dest) {
        CleaningVisitor cleaningVisitor = new CleaningVisitor(source, dest);
        cleaningVisitor.traverse(source);
        return cleaningVisitor.numDiscarded;
    }

    private ElementMeta createSafeElement(Element sourceEl) {
        Element dest = sourceEl.shallowClone();
        String sourceTag = sourceEl.tagName();
        Attributes destAttrs = dest.attributes();
        dest.clearAttributes();

        int numDiscarded = 0;
        Attributes sourceAttrs = sourceEl.attributes();
        for (Attribute sourceAttr : sourceAttrs) {
            if (safelist.isSafeAttribute(sourceTag, sourceEl, sourceAttr)) {
                String key = sourceAttr.getKey();
                String value = sourceAttr.getValue();

                if (safelist.shouldAbsUrl(sourceTag, key)) {
                    value = sourceEl.absUrl(key);
                    if (value.isEmpty()) {
                        value = sourceAttr.getValue();
                    }
                }
                Range.AttributeRange range = sourceAttrs.sourceRange(key);
                destAttrs.put(key, value);
                NodeInternals.attributeRange(destAttrs, key, range);
            } else {
                numDiscarded++;
            }
        }

        Attributes enforcedAttrs = safelist.getEnforcedAttributes(sourceTag);
        if (sourceEl.nameIs("a") && enforcedAttrs.get("rel").equals("nofollow")) {
            String href = sourceEl.absUrl("href");
            if (!href.isEmpty()) {
                try {
                    URL baseUrl = new URL(sourceEl.baseUri());
                    URL linkUrl = new URL(href);
                    String baseHost = baseUrl.getHost();
                    if (!baseHost.isEmpty() && baseHost.equalsIgnoreCase(linkUrl.getHost())) {
                        enforcedAttrs.remove("rel");
                    }
                } catch (MalformedURLException ignored) {
                }
            }
        }

        for (Attribute enforcedAttr : enforcedAttrs) {
            destAttrs.removeIgnoreCase(enforcedAttr.getKey());
            destAttrs.put(enforcedAttr.getKey(), enforcedAttr.getValue());
        }
        dest.attributes().addAll(destAttrs);
        return new ElementMeta(dest, numDiscarded);
    }

    private static class ElementMeta {
        Element el;
        int numAttribsDiscarded;

        ElementMeta(Element el, int numAttribsDiscarded) {
            this.el = el;
            this.numAttribsDiscarded = numAttribsDiscarded;
        }
    }

    private final class CleaningVisitor implements NodeVisitor {
        private int numDiscarded = 0;
        private final Element root;
        private Element destination;

        private CleaningVisitor(Element root, Element destination) {
            this.root = root;
            this.destination = destination;
        }

        @Override
        public void head(Node source, int depth) {
            if (source instanceof Element) {
                Element sourceEl = (Element) source;
                if (safelist.isSafeTag(sourceEl.normalName())) {
                    ElementMeta meta = processSafeElement(sourceEl, destination);
                    destination.appendChild(meta.el);
                    numDiscarded += meta.numAttribsDiscarded;
                    destination = meta.el;
                } else if (source != root) {
                    numDiscarded++;
                }
            } else if (source instanceof TextNode) {
                handleTextNode(source, destination);
            } else if (source instanceof DataNode && safelist.isSafeTag(source.parent().normalName())) {
                handleDataNode(source, destination);
            } else {
                numDiscarded++;
            }
        }

        @Override
        public void tail(Node source, int depth) {
            if (source instanceof Element && safelist.isSafeTag(source.normalName())) {
                destination = destination.parent();
            }
        }

        private ElementMeta processSafeElement(Element sourceEl, Element destination) {
            Element dest = sourceEl.shallowClone();
            String sourceTag = sourceEl.tagName();
            Attributes destAttrs = dest.attributes();
            dest.clearAttributes();

            int numDiscarded = 0;
            Attributes sourceAttrs = sourceEl.attributes();
            for (Attribute sourceAttr : sourceAttrs) {
                if (safelist.isSafeAttribute(sourceTag, sourceEl, sourceAttr)) {
                    String key = sourceAttr.getKey();
                    String value = sourceAttr.getValue();

                    if (safelist.shouldAbsUrl(sourceTag, key)) {
                        value = sourceEl.absUrl(key);
                        if (value.isEmpty()) {
                            value = sourceAttr.getValue();
                        }
                    }
                    Range.AttributeRange range = sourceAttrs.sourceRange(key);
                    destAttrs.put(key, value);
                    NodeInternals.attributeRange(destAttrs, key, range);
                } else {
                    numDiscarded++;
                }
            }

            Attributes enforcedAttrs = safelist.getEnforcedAttributes(sourceTag);
            if (sourceEl.nameIs("a") && enforcedAttrs.get("rel").equals("nofollow")) {
                String href = sourceEl.absUrl("href");
                if (!href.isEmpty()) {
                    try {
                        URL baseUrl = new URL(sourceEl.baseUri());
                        URL linkUrl = new URL(href);
                        String baseHost = baseUrl.getHost();
                        if (!baseHost.isEmpty() && baseHost.equalsIgnoreCase(linkUrl.getHost())) {
                            enforcedAttrs.remove("rel");
                        }
                    } catch (MalformedURLException ignored) {
                    }
                }
            }

            for (Attribute enforcedAttr : enforcedAttrs) {
                destAttrs.removeIgnoreCase(enforcedAttr.getKey());
                destAttrs.put(enforcedAttr.getKey(), enforcedAttr.getValue());
            }
            dest.attributes().addAll(destAttrs);
            return new ElementMeta(dest, numDiscarded);
        }

        private void handleTextNode(Node source, Element destination) {
            TextNode sourceText = (TextNode) source;
            TextNode destText = new TextNode(sourceText.getWholeText());
            destination.appendChild(destText);
        }

        private void handleDataNode(Node source, Element destination) {
            DataNode sourceData = (DataNode) source;
            DataNode destData = new DataNode(sourceData.getWholeData());
            destination.appendChild(destData);
        }
    }
}