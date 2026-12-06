private void normalizeAttributesCore(Attributes attributes, String namespace) {
    for (Attribute attribute : attributes) {
        String orig = attribute.getKey();
        String adjusted = adjustAttributeName(orig, namespace);
        if (!adjusted.equals(orig)) attribute.setKey(adjusted);
    }
}

private String adjustAttributeName(String orig, String namespace) {
    if (NamespaceSvg.equals(namespace)) {
        return adjustSvgAttributeName(orig);
    } else if (NamespaceMathml.equals(namespace) && equalsIgnoreAsciiCase(orig, "definitionURL")) {
        return "definitionURL";
    } else {
        return asciiLowerCase(orig);
    }
}

private String adjustSvgAttributeName(String orig) {
    for (String name : SvgAttributes) {
        if (equalsIgnoreAsciiCase(name, orig)) {
            return name;
        }
    }
    return asciiLowerCase(orig);
}