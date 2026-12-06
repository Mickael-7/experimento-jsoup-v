public static String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        Document w3cDoc = toW3CDom(doc);
        StringWriter writer = new StringWriter();
        Transformer transformer = createTransformer(w3cDoc, properties);
        transformer.transform(new DOMSource(w3cDoc), new StreamResult(writer));
        return writer.toString();
    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

private Document toW3CDom(Document doc) {
    Validate.notNull(doc);
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setNamespaceAware(true);
    try {
        return factory.newDocumentBuilder().newDocument();
    } catch (ParserConfigurationException e) {
        throw new IllegalStateException(e);
    }
}

private Transformer createTransformer(Document w3cDoc, @Nullable Map<String, String> properties) {
    TransformerFactory tf = TransformerFactory.newInstance();
    Transformer transformer = tf.newTransformer();
    if (properties != null)
        transformer.setOutputProperties(propertiesFromMap(properties));
    return transformer;
}

private Properties propertiesFromMap(Map<String, String> map) {
    Properties props = new Properties();
    props.putAll(map);
    return props;
}