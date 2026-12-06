private void normalizeSvgAttributes(Attributes attributes) {
    for (Attribute attribute : attributes) {
        String orig = attribute.getKey();
        String adjusted = null;
        for (String name : SvgAttributes) {
            if (equalsIgnoreAsciiCase(name, orig)) {
                adjusted = name;
                break;
            }
        }
        if (adjusted != null) {
            if (!adjusted.equals(orig)) attribute.setKey(adjusted);
        }
    }
}

private void normalizeMathmlAttributes(Attributes attributes) {
    for (Attribute attribute : attributes) {
        String orig = attribute.getKey();
        if (equalsIgnoreAsciiCase(orig, "definitionURL")) {
            attribute.setKey("definitionURL");
        }
    }
}

private void normalizeNamespaceAttributes(Attributes attributes, String namespace) {
    if (NamespaceSvg.equals(namespace)) {
        normalizeSvgAttributes(attributes);
    } else if (NamespaceMathml.equals(namespace)) {
        normalizeMathmlAttributes(attributes);
    }
}

public void normalizeAttributes(Attributes attributes, String namespace) {
    for (Attribute attribute : attributes) {
        String orig = attribute.getKey();
        String adjusted = null;
        if (NamespaceSvg.equals(namespace)) {
            adjusted = normalizeSvgAttribute(orig);
        } else if (NamespaceMathml.equals(namespace) && equalsIgnoreAsciiCase(orig, "definitionURL")) {
            adjusted = "definitionURL";
        }
        if (adjusted == null) adjusted = asciiLowerCase(orig);
        if (!adjusted.equals(orig)) attribute.setKey(adjusted);
    }
}

private String normalizeSvgAttribute(String orig) {
    for (String name : SvgAttributes) {
        if (equalsIgnoreAsciiCase(name, orig)) {
            return name;
        }
    }
    return asciiLowerCase(orig);
}