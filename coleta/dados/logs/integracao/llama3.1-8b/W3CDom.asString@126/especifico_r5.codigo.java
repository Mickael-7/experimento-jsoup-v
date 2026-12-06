package org.jsoup.helper;

import org.jsoup.internal.NamespaceBindings;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.CDataNode;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.ProcessingInstruction;
import org.jsoup.nodes.TextNode;
import org.jsoup.nodes.XmlDeclaration;
import org.jsoup.parser.Parser;
import org.jsoup.select.NodeVisitor;
import org.jsoup.select.Selector;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.jspecify.annotations.Nullable;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathFactoryConfigurationException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static javax.xml.transform.OutputKeys.METHOD;
import static org.jsoup.nodes.Document.OutputSettings.Syntax;

public class W3CDom {

    // ...

    /**
     * Serialize a W3C document to a String. Provide Properties to define output settings including if HTML or XML. If
     * you don't provide the properties ({@code null}), the output will be auto-detected based on the content of the
     * document.
     *
     * @param doc Document
     * @param properties (optional/nullable) the output properties to use. See {@link
     *     Transformer#setOutputProperties(Properties)} and {@link OutputKeys}
     * @return Document as string
     * @see #OutputHtml
     * @see #OutputXml
     * @see OutputKeys#ENCODING
     * @see OutputKeys#OMIT_XML_DECLARATION
     * @see OutputKeys#STANDALONE
     * @see OutputKeys#DOCTYPE_PUBLIC
     * @see OutputKeys#CDATA_SECTION_ELEMENTS
     * @see OutputKeys#INDENT
     * @see OutputKeys#MEDIA_TYPE
     */
    public static String asString(Document doc, @Nullable Map<String, String> properties) {
        return toW3C(doc, properties).toString();
    }

    private static class W3CDomToString implements NodeVisitor {

        private final Document doc;
        private final StringWriter writer;
        private final boolean omitXmlDeclaration;

        public W3CDomToString(Document doc, @Nullable Map<String, String> properties) {
            this.doc = doc;
            this.writer = new StringWriter();
            this.omitXmlDeclaration = properties != null && properties.containsKey(OutputKeys.OMIT_XML_DECLARATION);

            if (properties != null) {
                Transformer transformer = TransformerFactory.newInstance().newTransformer();
                transformer.setOutputProperties(propertiesFromMap(properties));
                transformer.transform(new DOMSource(doc), new StreamResult(writer));
            } else {
                Transformer transformer = TransformerFactory.newInstance().newTransformer();
                transformer.setOutputProperty(OutputKeys.METHOD, "xml");
                transformer.transform(new DOMSource(doc), new StreamResult(writer));
            }
        }

        @Override
        public void head(org.jsoup.nodes.Node source, int depth) {
            // do nothing
        }

        @Override
        public void tail(org.jsoup.nodes.Node source, int depth) {
            // do nothing
        }
    }

    private static class W3CDomToHtml implements NodeVisitor {

        private final Document doc;
        private final StringWriter writer;

        public W3CDomToHtml(Document doc) {
            this.doc = doc;
            this.writer = new StringWriter();
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.METHOD, "html");
            transformer.transform(new DOMSource(doc), new StreamResult(writer));
        }

        @Override
        public void head(org.jsoup.nodes.Node source, int depth) {
            // do nothing
        }

        @Override
        public void tail(org.jsoup.nodes.Node source, int depth) {
            // do nothing
        }
    }

    private static class W3CDomToXml implements NodeVisitor {

        private final Document doc;
        private final StringWriter writer;

        public W3CDomToXml(Document doc) {
            this.doc = doc;
            this.writer = new StringWriter();
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            transformer.transform(new DOMSource(doc), new StreamResult(writer));
        }

        @Override
        public void head(org.jsoup.nodes.Node source, int depth) {
            // do nothing
        }

        @Override
        public void tail(org.jsoup.nodes.Node source, int depth) {
            // do nothing
        }
    }

    private Document toW3C(Document doc, @Nullable Map<String, String> properties) {
        Validate.notNull(doc);
        DocumentBuilder builder;
        try {
            builder = factory.newDocumentBuilder();
            Document out = builder.newDocument();
            if (doc instanceof org.jsoup.nodes.Document) {
                org.jsoup.nodes.Document inDoc = (org.jsoup.nodes.Document) doc;
                out.setXmlStandalone(true);
                out.setDocumentURI(inDoc.location());
                builder.traverseDocument(inDoc);
            } else {
                builder.traverse((org.jsoup.nodes.Element) doc);
            }
            if (properties != null) {
                Transformer transformer = TransformerFactory.newInstance().newTransformer();
                transformer.setOutputProperties(propertiesFromMap(properties));
                transformer.transform(new DOMSource(out), new StreamResult(writer));
                return out;
            } else {
                Transformer transformer = TransformerFactory.newInstance().newTransformer();
                transformer.setOutputProperty(OutputKeys.METHOD, "xml");
                transformer.transform(new DOMSource(out), new StreamResult(writer));
                return out;
            }
        } catch (ParserConfigurationException | TransformerException e) {
            throw new IllegalStateException(e);
        }
    }

    // ...
}

public class W3CDom {
    // ...

    /**
     * Converts a jsoup Document to a W3C Document. The created nodes will link back to the original
     * jsoup nodes in the user property {@link #SourceProperty} (but after conversion, changes on one side will not
     * flow to the other). The input Element is used as a context node, but the whole surrounding jsoup Document is
     * converted. (If you just want a subtree converted, use {@link #convert(org.jsoup.nodes.Element, Document)}.)
     *
     * @param in jsoup element or doc
     * @return a W3C DOM Document representing the jsoup Document or Element contents.
     * @see #sourceNodes(NodeList, Class)
     * @see #contextNode(Document)
     */
    public Document fromJsoup(org.jsoup.nodes.Element in) {
        Validate.notNull(in);
        DocumentBuilder builder;
        try {
            builder = factory.newDocumentBuilder();
            Document out = builder.newDocument();
            org.jsoup.nodes.Document inDoc = in.ownerDocument();
            out.setXmlStandalone(true);
            // if in is Document, use the root element, not the wrapping document, as the context:
            org.jsoup.nodes.Element context = (in instanceof org.jsoup.nodes.Document) ? in.firstElementChild() : in;
            out.setUserData(ContextProperty, context, null);
            convert(inDoc != null ? inDoc : in, out);
            return out;
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Converts a jsoup element into the provided W3C Document. If required, you can set options on the output
     * document before converting.
     *
     * @param in jsoup element
     * @param out w3c doc
     * @see org.jsoup.helper.W3CDom#fromJsoup(org.jsoup.nodes.Element)
     */
    public void convert(org.jsoup.nodes.Element in, Document out) {
        W3CBuilder builder = new W3CBuilder(out);
        builder.namespaceAware = namespaceAware;
        org.jsoup.nodes.Document inDoc = in.ownerDocument();
        if (inDoc != null) {
            if (!StringUtil.isBlank(inDoc.location())) {
                out.setDocumentURI(inDoc.location());
            }
            builder.syntax = inDoc.outputSettings().syntax();
        }
        if (in instanceof org.jsoup.nodes.Document)
            builder.traverseDocument((org.jsoup.nodes.Document) in);
        else
            builder.traverse(in);
    }

    // ...
}

public class W3CDom {
    // ...

    /**
     * Evaluates an XPath query against the supplied document, and returns the results.
     *
     * @param xpath an XPath query
     * @param doc the document to evaluate against
     * @return the matches nodes
     */
    public NodeList selectXpath(String xpath, Document doc) {
        return selectXpath(xpath, (Node) doc);
    }

    /**
     * Evaluates an XPath query against the supplied context node, and returns the results.
     *
     * @param xpath an XPath query
     * @param contextNode the context node to evaluate against
     * @return the matches nodes
     */
    public NodeList selectXpath(String xpath, Node contextNode) {
        Validate.notEmptyParam(xpath, "xpath");
        Validate.notNullParam(contextNode, "contextNode");

        NodeList nodeList;
        try {
            // if there is a configured XPath factory, use that