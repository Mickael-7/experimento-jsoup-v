package org.jsoup.parser;

import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.parser.Parser.NamespaceMathml;
import static org.jsoup.parser.Parser.NamespaceSvg;

/** Applies the SVG and MathML name casing rules used when parsing HTML. */
final class ForeignNames {
    // ...

    private static final String[] SvgTags = {
        // ...
    };

    private static final String[] SvgAttributes = {
        // ...
    };

    private ForeignNames() {}

    static String tagName(String name, String namespace) {
        if (NamespaceSvg.equals(namespace)) {
            for (String svgName : SvgTags) {
                if (equalsIgnoreAsciiCase(svgName, name)) return svgName;
            }
        }
        return asciiLowerCase(name);
    }

    private static String adjustSvgAttribute(String orig) {
        for (String name : SvgAttributes) {
            if (equalsIgnoreAsciiCase(name, orig)) {
                return name;
            }
        }
        return asciiLowerCase(orig);
    }

    private static String adjustMathmlAttribute(String orig) {
        if (equalsIgnoreAsciiCase(orig, "definitionURL")) {
            return "definitionURL";
        }
        return asciiLowerCase(orig);
    }

    static void normalizeAttributes(Attributes attributes, String namespace) {
        for (Attribute attribute : attributes) {
            String orig = attribute.getKey();
            String adjusted;
            if (NamespaceSvg.equals(namespace)) {
                adjusted = adjustSvgAttribute(orig);
            } else if (NamespaceMathml.equals(namespace)) {
                adjusted = adjustMathmlAttribute(orig);
            } else {
                adjusted = asciiLowerCase(orig);
            }
            if (!adjusted.equals(orig)) attribute.setKey(adjusted);
        }
    }
}