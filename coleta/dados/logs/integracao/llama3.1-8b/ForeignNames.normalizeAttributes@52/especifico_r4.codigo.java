private static String normalizeSvgAttribute(String orig) {
    for (String name : SvgAttributes) {
        if (equalsIgnoreAsciiCase(name, orig)) {
            return name;
        }
    }
    return asciiLowerCase(orig);
}

private static String normalizeMathmlAttribute(String orig) {
    return equalsIgnoreAsciiCase(orig, "definitionURL") ? "definitionURL" : asciiLowerCase(orig);
}

private static String normalizeAttribute(String orig, String namespace) {
    return equalsIgnoreAsciiCase(namespace, NamespaceSvg) ? normalizeSvgAttribute(orig) : asciiLowerCase(orig);
}

public static void normalizeAttributes(Attributes attributes, String namespace) {
    for (Attribute attribute : attributes) {
        String orig = attribute.getKey();
        String adjusted = normalizeAttribute(orig, namespace);
        if (!adjusted.equals(orig)) {
            attribute.setKey(adjusted);
        }
    }
}