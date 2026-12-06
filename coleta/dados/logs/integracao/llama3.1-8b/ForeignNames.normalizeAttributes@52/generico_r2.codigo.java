package org.jsoup.parser;

import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.parser.Parser.NamespaceMathml;
import static org.jsoup.parser.Parser.NamespaceSvg;

public class ForeignNames {

    private static final String[] SvgTags = {
        "altGlyph", "altGlyphDef", "altGlyphItem", "animateColor", "animateMotion",
        "animateTransform", "clipPath", "feBlend", "feColorMatrix", "feComponentTransfer",
        "feComposite", "feConvolveMatrix", "feDiffuseLighting", "feDisplacementMap", "feDistantLight",
        "feDropShadow", "feFlood", "feFuncA", "feFuncB", "feFuncG", "feFuncR",
        "feGaussianBlur", "feImage", "feMerge", "feMergeNode", "feMorphology",
        "feOffset", "fePointLight", "feSpecularLighting", "feSpotLight", "feTile",
        "feTurbulence", "foreignObject", "glyphRef", "linearGradient", "radialGradient", "textPath"
    };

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

    private ForeignNames() {}

    private static String adjustName(String name, String namespace) {
        if (NamespaceSvg.equals(namespace)) {
            return tagName(name, namespace);
        } else if (NamespaceMathml.equals(namespace) && equalsIgnoreAsciiCase(name, "definitionURL")) {
            return "definitionURL";
        } else {
            return asciiLowerCase(name);
        }
    }

    private static String tagName(String name, String namespace) {
        if (NamespaceSvg.equals(namespace)) {
            for (String svgName : SvgTags) {
                if (equalsIgnoreAsciiCase(svgName, name)) return svgName;
            }
        }
        return asciiLowerCase(name);
    }

    public static void normalizeAttributes(Attributes attributes, String namespace) {
        for (Attribute attribute : attributes) {
            String orig = attribute.getKey();
            String adjusted = adjustName(orig, namespace);
            if (!adjusted.equals(orig)) attribute.setKey(adjusted);
        }
    }
}