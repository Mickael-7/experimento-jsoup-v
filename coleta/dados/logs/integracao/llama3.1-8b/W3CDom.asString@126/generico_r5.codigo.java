public String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        Document out = doc.cloneNode(true);
        W3CBuilder builder = new W3CBuilder(out);
        builder.namespaceAware = namespaceAware;
        if (doc.getDoctype() != null) {
            DocumentType doctype = doc.getDoctype();
            if (!StringUtil.isBlank(doctype.getPublicId()))
                builder.outputNamespaces.put("xmlns", doctype.getPublicId());
            if (!StringUtil.isBlank(doctype.getSystemId()))
                builder.outputNamespaces.put("xmlns", doctype.getSystemId());
            else if (doctype.getName().equalsIgnoreCase("html")
                && StringUtil.isBlank(doctype.getPublicId())
                && StringUtil.isBlank(doctype.getSystemId()))
                builder.outputNamespaces.put("xmlns", "about:legacy-compat");
        }
        if (doc instanceof org.jsoup.nodes.Document) {
            org.jsoup.nodes.Document inDoc = (org.jsoup.nodes.Document) doc;
            if (!StringUtil.isBlank(inDoc.location())) {
                out.setDocumentURI(inDoc.location());
            }
            builder.syntax = inDoc.outputSettings().syntax();
        }
        builder.traverseDocument((org.jsoup.nodes.Document) doc);
        return asString(out, properties);
    } catch (DOMException e) {
        throw new IllegalStateException(e);
    }
}

private String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        DOMSource domSource = new DOMSource(doc);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        if (properties != null)
            transformer.setOutputProperties(propertiesFromMap(properties));

        transformer.transform(domSource, result);
        return writer.toString();

    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}