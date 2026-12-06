public String asString(Document doc, @Nullable Map<String, String> properties) {
    if (doc == null) {
        throw new NullPointerException("doc");
    }
    if (properties == null) {
        properties = new HashMap<>();
    }
    return convert(doc, properties);
}

private String convert(Document doc, Map<String, String> properties) {
    try {
        DOMSource domSource = new DOMSource(doc);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        if (properties != null)
            transformer.setOutputProperties(propertiesFromMap(properties));

        if (doc.getDoctype() != null) {
            DocumentType doctype = doc.getDoctype();
            if (!StringUtil.isBlank(doctype.getPublicId()))
                transformer.setOutputProperty(OutputKeys.DOCTYPE_PUBLIC, doctype.getPublicId());
            if (!StringUtil.isBlank(doctype.getSystemId()))
                transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, doctype.getSystemId());
            // handle <!doctype html> for legacy dom.
            else if (doctype.getName().equalsIgnoreCase("html")
                && StringUtil.isBlank(doctype.getPublicId())
                && StringUtil.isBlank(doctype.getSystemId()))
                transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, "about:legacy-compat");
        }

        transformer.transform(domSource, result);
        return writer.toString();

    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

private Properties propertiesFromMap(Map<String, String> map) {
    Properties props = new Properties();
    props.putAll(map);
    return props;
}

private static HashMap<String, String> methodMap(String method) {
    HashMap<String, String> map = new HashMap<>();
    map.put(METHOD, method);
    return map;
}

private HashMap<String, String> OutputHtml() {
    return methodMap("html");
}

private HashMap<String, String> OutputXml() {
    return methodMap("xml");
}

public Document fromJsoup(org.jsoup.nodes.Document in) {
    return fromJsoup((org.jsoup.nodes.Element) in);
}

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

public void convert(org.jsoup.nodes.Document in, Document out) {
    convert((org.jsoup.nodes.Element) in, out);
}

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

private static class W3CBuilder implements NodeVisitor {
    private final Document doc;
    private final NamespaceBindings sourceNamespaces = new NamespaceBindings();
    private final NamespaceBindings outputNamespaces = new NamespaceBindings();
    private boolean namespaceAware = true;
    private Node dest;
    private Syntax syntax = Syntax.xml; // the syntax (to coerce attributes to). From the input doc if available.
    /*@Nullable*/ private final org.jsoup.nodes.Element contextElement; // todo - unsure why this can't be marked nullable?

    public W3CBuilder(Document doc) {
        this.doc = doc;
        dest = doc;
        sourceNamespaces.put("xml", Parser.NamespaceXml);
        outputNamespaces.put("xml", Parser.NamespaceXml);
        contextElement = (org.jsoup.nodes.Element) doc.getUserData(ContextProperty); // Track the context jsoup Element, so we can save the corresponding w3c element
    }

    // Traverse only nodes supported as W3C document children, and keep the first element as the root.
    private void traverseDocument(org.jsoup.nodes.Document source) {
        org.jsoup.nodes.Element root = source.firstElementChild();
        for (org.jsoup.nodes.Node child : source.childNodes()) {
            if (child == root || child instanceof org.jsoup.nodes.DocumentType ||
                child instanceof org.jsoup.nodes.Comment || child instanceof ProcessingInstruction ||
                child instanceof org.jsoup.nodes.XmlDeclaration)
                traverse(child);
        }
    }

    @Override
    public void head(org.jsoup.nodes.Node source, int depth) {
        if (source instanceof org.jsoup.nodes.Element)
            appendElement((org.jsoup.nodes.Element) source, depth);
        else if (source instanceof org.jsoup.nodes.DocumentType)
            appendDocumentType((org.jsoup.nodes.DocumentType) source);
        else if (source instanceof CDataNode)
            appendCdata((CDataNode) source);
        else if (source instanceof TextNode)
            append(doc.createTextNode(((TextNode) source).getWholeText()), source);
        else if (source instanceof Comment)
            append(doc.createComment(((Comment) source).getData()), source);
        else if (source instanceof DataNode)
            append(doc.createTextNode(((DataNode) source).getWholeData()), source);
        else if (source instanceof ProcessingInstruction)
            appendProcessingInstruction((ProcessingInstruction) source);
        else if (source instanceof XmlDeclaration)
            appendProcessingInstruction((XmlDeclaration) source);

    }

    // XmlDeclaration also represents <!name ...> nodes; XML declarations are reserved by the W3C DOM.
    private void appendProcessingInstruction(ProcessingInstruction source) {
        if (!source.outerHtml().startsWith("<?") || source.target().equalsIgnoreCase("xml")) return;
        try {
            append(doc.createProcessingInstruction(source.target(), source.data()), source);
        } catch (DOMException ignored) {
            // invalid programmatic processing instruction dropped
        }
    }

    private void appendElement(org.jsoup.nodes.Element source, int depth) {
        if (depth == 0)
            seedSourceNamespaces(source);
        sourceNamespaces.pushScope();
        outputNamespaces.pushScope();
        sourceNamespaces.applyDeclarations(source.attributes());
        String namespace = namespaceAware ? w3cNamespace(source) : null;
        String tagName = w3cSafeName(source.tagName(), Syntax.xml);
        Element el;
        try {
            // use an empty namespace if none is present but the tag name has a prefix
            String imputedNamespace = namespace == null && tagName.contains(":") ? "" : namespace;
            el = doc.createElementNS(imputedNamespace, tagName);
        } catch (DOMException ignored) {
            // If the Normalize didn't get it XML / W3C safe, inserts as plain text
            append(doc.createTextNode("<" + tagName + ">"), source);
            return;
        }
        copyAttributes(source, el);
        append(el, source);
        if (source == contextElement)
            doc.setUserData(ContextNodeProperty, el, null);
        dest = el; // descend
    }

    // Keep the doctype in document order; invalid doctypes cannot be represented.
    private void appendDocumentType(org.jsoup.nodes.DocumentType source) {
        try {
            DocumentType type = doc.getImplementation().createDocumentType(source.name(), source.publicId(), source.systemId());
            append(type, source);
        } catch (DOMException ignored) {
            // invalid / empty doctype dropped
        }
    }

    // Preserve CDATA where possible; programmatic content may be invalid for a W3C CDATA node.
    private void appendCdata(org.jsoup.nodes.CDataNode source) {
        try {
            append(doc.createCDATASection(source.getWholeText()), source);
        } catch (DOMException ignored) {
            append(doc.createTextNode(source.getWholeText()), source);
        }
    }

    private void append(Node append, org.jsoup.nodes.Node source) {
        append.setUserData(SourceProperty, source, null);
        dest.appendChild(append);
    }

    @Override
    public void tail(org.jsoup.nodes.Node source, int depth) {
        // head may emit an unrepresentable element as text without descending, so only ascend from its matching output element
        if (source instanceof org.jsoup.nodes.Element && dest.getUserData(SourceProperty) == source &&
            dest.getParentNode() != null) {
            dest = dest.getParentNode(); // undescend
        }
        if (source instanceof org.jsoup.nodes.Element) {
            sourceNamespaces.popScope();
            outputNamespaces.popScope();
        }
    }

    /** Copies namespace declarations first so source attribute order does not affect binding resolution. */
    private void copyAttributes(org.jsoup.nodes.Element jEl, Element wEl) {
        Attributes attributes = jEl.attributes();
        for (Attribute attribute : attributes) {
            if (NamespaceBindings.isDeclaration(attribute.getKey()))
                copyAttribute(wEl, attribute);
        }
        for (Attribute attribute : attributes) {
            if (!NamespaceBindings.isDeclaration(attribute.getKey()))
                copyAttribute(wEl, attribute);
        }
    }

    /** Copies an attribute using the closest W3C representation. */
    private void copyAttribute(Element wEl, Attribute attribute) {
        // preserve DOM-compatible HTML names; otherwise normalize as XML, and skip if still unrepresentable
        if (!trySetAttribute(wEl, attribute, syntax) && syntax != Syntax.xml)
            trySet