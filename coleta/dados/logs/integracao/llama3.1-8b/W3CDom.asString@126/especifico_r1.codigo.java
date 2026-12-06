public String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        DOMSource domSource = new DOMSource(doc);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();

        if (properties != null) {
            Map<String, String> outputProperties = propertiesFromMap(properties);
            transformer.setOutputProperties(outputProperties);
        }

        if (doc.getDoctype() != null) {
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

private HashMap<String, String> outputProperties(Map<String, String> properties) {
    return methodMap(getOutputMethod(properties));
}

private String getOutputMethod(Map<String, String> properties) {
    if (properties == null) return null;
    return properties.get(METHOD);
}

private String getOutputEncoding(Map<String, String> properties) {
    if (properties == null) return null;
    return properties.get(ENCODING);
}

private String getOmitXmlDeclaration(Map<String, String> properties) {
    if (properties == null) return null;
    return properties.get(OMIT_XML_DECLARATION);
}

private String getOutputFormat(Map<String, String> properties) {
    if (properties == null) return null;
    return properties.get(STANDALONE);
}

private static final String ENCODING = "encoding";
private static final String OMIT_XML_DECLARATION = "omit-xml-declaration";
private static final String STANDALONE = "standalone";

public class W3CDom {
    // ...

    public String asString(Document doc, @Nullable Map<String, String> properties) {
        return fromJsoup(doc, asJsoupDocument(doc), properties);
    }

    private String fromJsoup(Document doc, org.jsoup.nodes.Document jsoupDoc, Map<String, String> properties) {
        try {
            DOMSource domSource = new DOMSource(doc);
            StringWriter writer = new StringWriter();
            StreamResult result = new StreamResult(writer);
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();

            if (properties != null) {
                Map<String, String> outputProperties = outputProperties(properties);
                transformer.setOutputProperties(outputProperties);
            }

            transformer.transform(domSource, result);
            return writer.toString();

        } catch (TransformerException e) {
            throw new IllegalStateException(e);
        }
    }

    private org.jsoup.nodes.Document asJsoupDocument(Document doc) {
        return newJsoupDocument(doc);
    }

    private org.jsoup.nodes.Document newJsoupDocument(Document doc) {
        W3CBuilder builder = new W3CBuilder(doc);
        builder.traverseDocument((org.jsoup.nodes.Document) doc);
        return (org.jsoup.nodes.Document) doc;
    }

    // ...
}

private static class W3CBuilder implements NodeVisitor {
    // ...

    public W3CBuilder(Document doc) {
        this.doc = doc;
        dest = doc;
        sourceNamespaces.put("xml", Parser.NamespaceXml);
        outputNamespaces.put("xml", Parser.NamespaceXml);
        contextElement = (org.jsoup.nodes.Element) doc.getUserData(ContextProperty); // Track the context jsoup Element, so we can save the corresponding w3c element
    }

    // ...

    private void traverseDocument(org.jsoup.nodes.Document source) {
        org.jsoup.nodes.Element root = source.firstElementChild();
        for (org.jsoup.nodes.Node child : source.childNodes()) {
            if (child == root || child instanceof org.jsoup.nodes.DocumentType ||
                child instanceof org.jsoup.nodes.Comment || child instanceof ProcessingInstruction ||
                child instanceof org.jsoup.nodes.XmlDeclaration)
                traverse(child);
        }
    }

    // ...
}

public class W3CDom {
    // ...

    public Document fromJsoup(Document doc) {
        return fromJsoup(doc, null);
    }

    public Document fromJsoup(Document doc, Map<String, String> properties) {
        W3CBuilder builder = new W3CBuilder(doc);
        builder.namespaceAware = namespaceAware;
        builder.traverseDocument((org.jsoup.nodes.Document) doc);
        return doc;
    }

    // ...
}