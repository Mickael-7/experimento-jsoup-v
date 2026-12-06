public static String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        DOMSource domSource = new DOMSource(doc);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        if (properties != null)
            transformer.setOutputProperties(propertiesFromMap(properties));

        handleDoctype(transformer, doc);

        transformer.transform(domSource, result);
        return writer.toString();

    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

private static void handleDoctype(Transformer transformer, Document doc) {
    DocumentType doctype = doc.getDoctype();
    if (doctype != null) {
        if (!StringUtil.isBlank(doctype.getPublicId())) {
            transformer.setOutputProperty(OutputKeys.DOCTYPE_PUBLIC, doctype.getPublicId());
        }
        if (!StringUtil.isBlank(doctype.getSystemId())) {
            transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, doctype.getSystemId());
        } else if (doctype.getName().equalsIgnoreCase("html")
                && StringUtil.isBlank(doctype.getPublicId())
                && StringUtil.isBlank(doctype.getSystemId())) {
            transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, "about:legacy-compat");
        }
    }
}

static Properties propertiesFromMap(Map<String, String> map) {
    Properties props = new Properties();
    props.putAll(map);
    return props;
}