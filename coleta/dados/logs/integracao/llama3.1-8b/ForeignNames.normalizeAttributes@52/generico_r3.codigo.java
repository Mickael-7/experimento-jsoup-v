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
        "altGlyph", "altGlyphDef", "altGlyphItem", "animateColor", "animateMotion",
        "animateTransform", "clipPath", "feBlend", "feColorMatrix", "feComponentTransfer",
        "feComposite", "feConvolveMatrix", "feDiffuseLighting", "feDisplacementMap", "feDistantLight",
        "feDropShadow", "feFlood", "feFuncA", "feFuncB", "feFuncG", "feFuncR",
        "feGaussianBlur", "feImage", "feMerge", "feMergeNode", "feMorphology",
        "feOffset", "fePointLight", "feSpecularLighting", "feSpotLight", "feTile",
        "feTurbulence", "foreignObject", "glyphRef", "linearGradient", "radialGradient", "textPath"
    };

    // ...

    private static final String[] SvgAttributes = {
        "attributeName", "attributeType", "baseFrequency", "baseProfile", "calcMode",
        "clipPathUnits", "diffuseConstant", "edgeMode", "filterUnits", "glyphRef",
        "gradientTransform", "gradientUnits", "kernelMatrix", "kernelUnitLength", "keyPoints",
        "keySplines", "keyTimes", "lengthAdjust", "limitingConeAngle", "markerHeight",
        "markerUnits", "markerWidth", "maskContentUnits", "maskUnits", "numOctaves",
        "pathLength", "patternContentUnits", "patternTransform", "patternUnits", "pointsAtX",
        "pointsAtY", "pointsAtZ", "preserveAlpha", "preserveAspectRatio", "primitiveUnits",
        "refX", "refY", "repeatCount", "repeatDur", "requiredExtensions",
        "requiredFeatures", "specularConstant", "specularExponent", "spreadMethod", "startOffset",
        "stdDeviation", "stitchTiles", "surfaceScale", "systemLanguage", "tableValues",
        "targetX", "targetY", "textLength", "viewBox", "viewTarget",
        "xChannelSelector", "yChannelSelector", "zoomAndPan"
    };

    private static boolean isSvgAttribute(String name) {
        return contains(SvgAttributes, name);
    }

    private static boolean isSvgTag(String name) {
        return contains(SvgTags, name);
    }

    private static boolean contains(String[] array, String value) {
        for (String element : array) {
            if (equalsIgnoreAsciiCase(element, value)) return true;
        }
        return false;
    }

    private static String adjustAttributeName(String attribute, String namespace) {
        if (NamespaceSvg.equals(namespace)) {
            return isSvgAttribute(attribute) ? attribute : asciiLowerCase(attribute);
        } else if (NamespaceMathml.equals(namespace) && equalsIgnoreAsciiCase(attribute, "definitionURL")) {
            return "definitionURL";
        } else {
            return asciiLowerCase(attribute);
        }
    }

    static void normalizeAttributes(Attributes attributes, String namespace) {
        for (Attribute attribute : attributes) {
            String orig = attribute.getKey();
            String adjusted = adjustAttributeName(orig, namespace);
            if (!adjusted.equals(orig)) attribute.setKey(adjusted);
        }
    }
}