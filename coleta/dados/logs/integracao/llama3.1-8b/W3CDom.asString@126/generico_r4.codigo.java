public String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        DOMSource domSource = new DOMSource(doc);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);

        // Get the transformer factory and create a new transformer
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();

        // If properties are provided, set them on the transformer
        if (properties != null) {
            transformer.setOutputProperties(propertiesFromMap(properties));
        }

        // Set the output properties for the document type
        if (doc.getDoctype() != null) {
            DocumentType doctype = doc.getDoctype();
            if (!StringUtil.isBlank(doctype.getPublicId())) {
                transformer.setOutputProperty(OutputKeys.DOCTYPE_PUBLIC, doctype.getPublicId());
            }
            if (!StringUtil.isBlank(doctype.getSystemId())) {
                transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, doctype.getSystemId());
            }
            // Handle <!doctype html> for legacy dom
            else if (doctype.getName().equalsIgnoreCase("html")
                    && StringUtil.isBlank(doctype.getPublicId())
                    && StringUtil.isBlank(doctype.getSystemId())) {
                transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, "about:legacy-compat");
            }
        }

        // Transform the source to the result
        transformer.transform(domSource, result);

        // Return the result as a string
        return writer.toString();
    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

// New method to convert a map to properties
static Properties propertiesFromMap(Map<String, String> map) {
    Properties props = new Properties();
    props.putAll(map);
    return props;
}

// New method to create a map for output settings
public static Map<String, String> outputSettings(Syntax syntax) {
    Map<String, String> map = new HashMap<>();
    map.put(METHOD, syntax == Syntax.html ? "html" : "xml");
    return map;
}

// New method to create a map for HTML output
public static Map<String, String> outputHtml() {
    return outputSettings(Syntax.html);
}

// New method to create a map for XML output
public static Map<String, String> outputXml() {
    return outputSettings(Syntax.xml);
}

// Updated the asString method to use the new outputSettings method
public String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        DOMSource domSource = new DOMSource(doc);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);

        // Get the transformer factory and create a new transformer
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();

        // If properties are provided, set them on the transformer
        if (properties != null) {
            transformer.setOutputProperties(propertiesFromMap(properties));
        }

        // Set the output properties for the document type
        if (doc.getDoctype() != null) {
            DocumentType doctype = doc.getDoctype();
            if (!StringUtil.isBlank(doctype.getPublicId())) {
                transformer.setOutputProperty(OutputKeys.DOCTYPE_PUBLIC, doctype.getPublicId());
            }
            if (!StringUtil.isBlank(doctype.getSystemId())) {
                transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, doctype.getSystemId());
            }
            // Handle <!doctype html> for legacy dom
            else if (doctype.getName().equalsIgnoreCase("html")
                    && StringUtil.isBlank(doctype.getPublicId())
                    && StringUtil.isBlank(doctype.getSystemId())) {
                transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, "about:legacy-compat");
            }
        }

        // Transform the source to the result
        transformer.transform(domSource, result);

        // Return the result as a string
        return writer.toString();
    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

// New method to get the output settings
public static Map<String, String> getOutputSettings(Syntax syntax) {
    return outputSettings(syntax);
}

// Updated the asString method to use the new getOutputSettings method
public String asString(Document doc, @Nullable Map<String, String> properties) {
    try {
        DOMSource domSource = new DOMSource(doc);
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);

        // Get the transformer factory and create a new transformer
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();

        // If properties are provided, set them on the transformer
        if (properties != null) {
            transformer.setOutputProperties(propertiesFromMap(properties));
        }

        // Set the output properties for the document type
        if (doc.getDoctype() != null) {
            DocumentType doctype = doc.getDoctype();
            if (!StringUtil.isBlank(doctype.getPublicId())) {
                transformer.setOutputProperty(OutputKeys.DOCTYPE_PUBLIC, doctype.getPublicId());
            }
            if (!StringUtil.isBlank(doctype.getSystemId())) {
                transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, doctype.getSystemId());
            }
            // Handle <!doctype html> for legacy dom
            else if (doctype.getName().equalsIgnoreCase("html")
                    && StringUtil.isBlank(doctype.getPublicId())
                    && StringUtil.isBlank(doctype.getSystemId())) {
                transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, "about:legacy-compat");
            }
        }

        // Set the output settings
        Syntax syntax = getOutputSyntax(doc);
        if (syntax != null) {
            Map<String, String> outputSettings = getOutputSettings(syntax);
            if (outputSettings != null) {
                transformer.setOutputProperties(outputSettings);
            }
        }

        // Transform the source to the result
        transformer.transform(domSource, result);

        // Return the result as a string
        return writer.toString();
    } catch (TransformerException e) {
        throw new IllegalStateException(e);
    }
}

// New method to get the output syntax
public static Syntax getOutputSyntax(Document doc) {
    // Check if the document has a doctype
    if (doc.getDoctype() != null) {
        // If the doctype is HTML, return HTML syntax
        if (doc.getDoctype().getName().equalsIgnoreCase("html")) {
            return Syntax.html;
        }
        // If the doctype is XML, return XML syntax
        else if (doc.getDoctype().getName().equalsIgnoreCase("xml")) {
            return Syntax.xml;
        }
    }
    // If the document does not have a doctype, return HTML syntax
    return Syntax.html;
}