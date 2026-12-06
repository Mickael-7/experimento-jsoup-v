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
    try {
        return transform(doc, properties, new DomTransformers());
    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

/**
 * Transform a document into a string.
 */
private static class DomTransformers implements Transformer {

    private static final String DEFAULT_OUTPUT_METHOD = "xml";

    @Override
    public void transform(DOMSource source, StreamResult result) throws TransformerException {
        Document doc = source.getNode();
        Map<String, String> outputProperties = getDefaultOutputProperties(doc, result.getWriter());
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        if (outputProperties != null)
            transformer.setOutputProperties(outputProperties);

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

        transformer.transform(source, result);
    }

    private Map<String, String> getDefaultOutputProperties(Document doc, Writer writer) {
        String outputMethod = getOutputMethod(doc);
        Map<String, String> properties = new HashMap<>();
        properties.put(OutputKeys.METHOD, outputMethod);
        if (outputMethod.equalsIgnoreCase("html"))
            properties.putAll(OutputHtml());
        else
            properties.putAll(OutputXml());
        return properties;
    }

    private String getOutputMethod(Document doc) {
        if (doc instanceof Element)
            return ((Element) doc).getTagName().toLowerCase().startsWith("html") ? "html" : "xml";
        return DEFAULT_OUTPUT_METHOD;
    }
}

/**
 * Get the default output properties for the given document.
 *
 * @param doc document
 * @param writer writer
 * @return the default output properties
 */
private static Map<String, String> getDefaultOutputProperties(Document doc, Writer writer) {
    // ...
}

/**
 * Get the output method for the given document.
 *
 * @param doc document
 * @return the output method
 */
private static String getOutputMethod(Document doc) {
    // ...
}