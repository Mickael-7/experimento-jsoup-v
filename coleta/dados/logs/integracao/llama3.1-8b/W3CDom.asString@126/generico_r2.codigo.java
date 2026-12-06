public String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        Properties outputProperties = propertiesFromMap(properties);
        if (outputProperties == null) {
            outputProperties = Properties.empty();
        }
        if (doc.getDoctype() != null) {
            DocumentType doctype = doc.getDoctype();
            if (!StringUtil.isBlank(doctype.getPublicId())) {
                outputProperties.setProperty(OutputKeys.DOCTYPE_PUBLIC, doctype.getPublicId());
            }
            if (!StringUtil.isBlank(doctype.getSystemId())) {
                outputProperties.setProperty(OutputKeys.DOCTYPE_SYSTEM, doctype.getSystemId());
            } else if (doctype.getName().equalsIgnoreCase("html")
                    && StringUtil.isBlank(doctype.getPublicId())
                    && StringUtil.isBlank(doctype.getSystemId())) {
                outputProperties.setProperty(OutputKeys.DOCTYPE_SYSTEM, "about:legacy-compat");
            }
        }
        return transform(doc, outputProperties);
    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

private String transform(Document doc, Properties outputProperties) throws TransformerException {
    DOMSource domSource = new DOMSource(doc);
    StringWriter writer = new StringWriter();
    StreamResult result = new StreamResult(writer);
    TransformerFactory tf = TransformerFactory.newInstance();
    Transformer transformer = tf.newTransformer();
    transformer.setOutputProperties(outputProperties);
    transformer.transform(domSource, result);
    return writer.toString();
}

private Properties propertiesFromMap(Map<String, String> map) {
    if (map == null) {
        return Properties.empty();
    }
    Properties props = new Properties();
    props.putAll(map);
    return props;
}

private static class Properties {
    private static final Properties EMPTY = new Properties();

    private Properties() {}

    public static Properties empty() {
        return EMPTY;
    }
}