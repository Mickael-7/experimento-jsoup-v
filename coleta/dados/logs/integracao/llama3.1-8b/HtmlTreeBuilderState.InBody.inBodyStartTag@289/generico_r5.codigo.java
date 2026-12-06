private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    String name = startTag.normalName();

    if (name.equals("html")) {
        mergeAttributes(startTag, tb.getDocument());
        return true;
    }

    if (name.equals("body")) {
        mergeAttributes(startTag, tb.getFromStack("html"));
        return true;
    }

    // ... other cases ...

    if (inSorted(name, Constants.InBodyStartToHead)) {
        return tb.process(t, InHead);
    }

    Tag tag = tb.tagFor(startTag);
    TokeniserState textState = tag.textState();

    if (textState != null) {
        return HandleTextState(startTag, tb, textState);
    }

    // ... other cases ...

    return processStartTag(name, startTag, tb);
}

private boolean processStartTag(String name, Token.StartTag startTag, HtmlTreeBuilder tb) {
    switch (name) {
        case "a":
            // ...
        case "span":
            // ...
        case "li":
            // ...
        case "html":
            // ...
        case "body":
            // ...
        case "frameset":
            // ...
        case "form":
            // ...
        case "plaintext":
            // ...
        case "button":
            // ...
        case "nobr":
            // ...
        case "table":
            // ...
        case "input":
            // ...
        case "hr":
            // ...
        case "image":
            // ...
        case "textarea":
            // ...
        case "xmp":
            // ...
        case "iframe":
            // ...
        case "noembed":
            // ...
        case "noscript":
            // ...
        case "select":
            // ...
        case "math":
            // ...
        case "svg":
            // ...
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            // ...
        case "pre":
        case "listing":
            // ...
        case "dd":
        case "dt":
            // ...
        case "option":
            // ...
        case "optgroup":
            // ...
        case "rb":
        case "rtc":
            // ...
        case "rp":
        case "rt":
            // ...
        case "area":
        case "br":
        case "embed":
        case "keygen":
        case "wbr":
            // ...
        case "b":
        case "big":
        case "code":
        case "em":
        case "font":
        case "i":
        case "s":
        case "small":
        case "strike":
        case "strong":
        case "tt":
        case "u":
            // ...
        default:
            // ...
    }

    return true;
}

private boolean mergeAttributes(Token.StartTag source, Element dest) {
    if (!source.hasAttributes()) return true;

    Attributes destAttrs = dest.attributes();
    source.finaliseAttributeRanges(source.treeBuilder.settings);

    for (Attribute attr : source.attributes) {
        if (destAttrs.size() >= Token.Tag.MaxAttributes) break;
        if (!destAttrs.hasKey(attr.getKey())) {
            Range.AttributeRange range = attr.sourceRange();
            destAttrs.put(attr);
            NodeInternals.attributeRange(destAttrs, attr.getKey(), range);
        }
    }

    return true;
}