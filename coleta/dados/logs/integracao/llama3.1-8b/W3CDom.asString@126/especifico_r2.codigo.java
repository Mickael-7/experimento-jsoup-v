public String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        DOMSource domSource = new DOMSource(doc);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);
        Transformer transformer = getTransformer(properties);
        transformer.transform(domSource, result);
        return writer.toString();
    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

private Transformer getTransformer(@Nullable Map<String, String> properties) {
    TransformerFactory tf = TransformerFactory.newInstance();
    return tf.newTransformer();
}

private Transformer getTransformer(Map<String, String> properties, boolean doctypeHandling) {
    TransformerFactory tf = TransformerFactory.newInstance();
    Transformer transformer = tf.newTransformer();
    if (properties != null)
        transformer.setOutputProperties(propertiesFromMap(properties));
    if (doctypeHandling) {
        DocumentType doctype = doc.getDoctype();
        if (!StringUtil.isBlank(doctype.getPublicId()))
            transformer.setOutputProperty(OutputKeys.DOCTYPE_PUBLIC, doctype.getPublicId());
        if (!StringUtil.isBlank(doctype.getSystemId()))
            transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, doctype.getSystemId());
        else if (doctype.getName().equalsIgnoreCase("html")
            && StringUtil.isBlank(doctype.getPublicId())
            && StringUtil.isBlank(doctype.getSystemId()))
            transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, "about:legacy-compat");
    }
    return transformer;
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

private static HashMap<String, String> OutputHtml() {
    return methodMap("html");
}

private static HashMap<String, String> OutputXml() {
    return methodMap("xml");
}

public String asString(Document doc) {
    return asString(doc, null);
}

public String asString(Document doc, Map<String, String> properties) {
    return asString(doc, properties);
}

private String asString(Document doc, Map<String, String> properties, boolean doctypeHandling) {
    try {
        DOMSource domSource = new DOMSource(doc);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);
        Transformer transformer = getTransformer(properties, doctypeHandling);
        transformer.transform(domSource, result);
        return writer.toString();
    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

public String asString(Document doc, Map<String, String> properties, boolean doctypeHandling) {
    return asString(doc, properties, doctypeHandling);
}

private Transformer getTransformer(Map<String, String> properties, boolean doctypeHandling) {
    TransformerFactory tf = TransformerFactory.newInstance();
    Transformer transformer = tf.newTransformer();
    if (properties != null)
        transformer.setOutputProperties(propertiesFromMap(properties));
    if (doctypeHandling) {
        DocumentType doctype = doc.getDoctype();
        if (!StringUtil.isBlank(doctype.getPublicId()))
            transformer.setOutputProperty(OutputKeys.DOCTYPE_PUBLIC, doctype.getPublicId());
        if (!StringUtil.isBlank(doctype.getSystemId()))
            transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, doctype.getSystemId());
        else if (doctype.getName().equalsIgnoreCase("html")
            && StringUtil.isBlank(doctype.getPublicId())
            && StringUtil.isBlank(doctype.getSystemId()))
            transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, "about:legacy-compat");
    }
    return transformer;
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

private static HashMap<String, String> OutputHtml() {
    return methodMap("html");
}

private static HashMap<String, String> OutputXml() {
    return methodMap("xml");
}

public String asString(Document doc) {
    return asString(doc, null, false);
}

public String asString(Document doc, Map<String, String> properties) {
    return asString(doc, properties, false);
}

public String asString(Document doc, Map<String, String> properties, boolean doctypeHandling) {
    return asString(doc, properties, doctypeHandling);
}

public String asString(Document doc, Map<String, String> properties, boolean doctypeHandling) {
    return asString(doc, properties, doctypeHandling);
}

private String asString(Document doc, Map<String, String> properties) {
    return asString(doc, properties, false);
}

private String asString(Document doc, Map<String, String> properties, boolean doctypeHandling) {
    return asString(doc, properties, doctypeHandling);
}

public String asString(Document doc, Map<String, String> properties) {
    return asString(doc, properties);
}

public String asString(Document doc) {
    return asString(doc);
}

public String asString(Document doc, Map<String, String> properties, boolean doctypeHandling) {
    return asString(doc, properties, doctypeHandling);
}

public String asString(Document doc, Map<String, String> properties) {
    return asString(doc, properties);
}

public String asString(Document doc, Map<String, String> properties) {
    return asString(doc, properties);
}

public String asString(Document doc) {
    return asString(doc);
}

public String asString(Document doc, Map<String, String> properties, boolean doctypeHandling) {
    return asString(doc, properties, doctypeHandling);
}

public String asString(Document doc, Map<String, String> properties, boolean doctypeHandling) {
    return asString(doc, properties, doctypeHandling);
}

public String asString(Document doc, Map<String, String> properties) {
    return asString(doc, properties);
}

public String asString(Document doc) {
    return asString(doc);
}

public String asString(Document doc, Map<String, String> properties, boolean doctypeHandling) {
    return asString(doc, properties, doctypeHandling);
}

public String asString(Document doc, Map<String, String> properties) {
    return asString(doc, properties);
}

private void convert(org.jsoup.nodes.Document in, Document out) {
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

private void convert(org.jsoup.nodes.Element in, Document out) {
    W3CBuilder builder = new W3CBuilder(out);
    builder.namespaceAware = namespaceAware;
    org.jsoup.nodes.Document inDoc = in.ownerDocument();
    if (inDoc != null) {
        if (!StringUtil.isBlank(inDoc.location())) {
            out.setDocumentURI(inDoc.location());
        }
        builder.syntax = inDoc.outputSettings().syntax();
    }
    builder.traverse(in);
}

public void convert(org.jsoup.nodes.Document in, Document out) {
    convert(in, out);
}

public void convert(org.jsoup.nodes.Element in, Document out) {
    convert(in, out);
}

public void convert(org.jsoup.nodes.Document in) {
    convert(in, fromJsoup(in));
}

public void convert(org.jsoup.nodes.Element in) {
    convert(in, fromJsoup(in));
}