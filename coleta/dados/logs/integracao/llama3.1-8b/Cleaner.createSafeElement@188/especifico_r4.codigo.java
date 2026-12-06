private ElementMeta createSafeElement(Element sourceEl) {
    String sourceTag = sourceEl.tagName();
    Attributes destAttrs = sourceEl.shallowClone().attributes();
    destAttrs.clear();

    int numDiscarded = 0;
    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (safelist.isSafeAttribute(sourceTag, sourceEl, sourceAttr)) {
            String key = sourceAttr.getKey();
            String value = sourceAttr.getValue();

            if (safelist.shouldAbsUrl(sourceTag, key)) {
                value = sourceEl.absUrl(key);
                if (value.isEmpty()) // could not be made abs; leave as-is to allow custom unknown protocols
                    value = sourceAttr.getValue();
            }
            Range.AttributeRange range = sourceAttrs.sourceRange(key);
            destAttrs.put(key, value);
            NodeInternals.attributeRange(destAttrs, key, range);
        } else
            numDiscarded++;
    }

    Attributes enforcedAttrs = safelist.getEnforcedAttributes(sourceTag);
    if (sourceEl.nameIs("a") && enforcedAttrs.get("rel").equals("nofollow")) {
        String href = sourceEl.absUrl("href");
        if (!href.isEmpty()) {
            try {
                URL baseUrl = new URL(sourceEl.baseUri());
                URL linkUrl = new URL(href);
                String baseHost = baseUrl.getHost();
                if (!baseHost.isEmpty() && baseHost.equalsIgnoreCase(linkUrl.getHost())) // same site, so don't set the nofollow
                    enforcedAttrs.remove("rel");
            } catch (MalformedURLException ignored) {}
        }
    }

    for (Attribute enforcedAttr : enforcedAttrs) {
        destAttrs.removeIgnoreCase(enforcedAttr.getKey());
        destAttrs.put(enforcedAttr.getKey(), enforcedAttr.getValue());
    }
    destAttrs.addAll(sourceEl.attributes()); // re-attach, if removed in clear
    return new ElementMeta(sourceEl.shallowClone(), numDiscarded);
}

private void copySafeElement(Element source, Element dest) {
    ElementMeta meta = createSafeElement(source);
    dest.appendChild(meta.el);
}

private void copySafeNodes(Element source, Element dest) {
    source.childNodes().forEach(child -> {
        if (child instanceof Element) {
            Element element = (Element) child;
            if (safelist.isSafeTag(element.normalName())) {
                copySafeElement(element, dest);
            } else
                dest.appendChild(element.shallowClone());
        } else if (child instanceof TextNode)
            dest.appendChild(new TextNode(((TextNode) child).getWholeText()));
        else if (child instanceof DataNode && safelist.isSafeTag(child.parent().normalName()))
            dest.appendChild(new DataNode(((DataNode) child).getWholeData()));
        else
            dest.appendChild(child.shallowClone());
    });
}

private void copySafeAttributes(Element source, Element dest) {
    Attributes sourceAttrs = source.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (safelist.isSafeAttribute(source.tagName(), source, sourceAttr)) {
            String key = sourceAttr.getKey();
            String value = sourceAttr.getValue();
            dest.attr(key, value);
        }
    }
}

private void copySafeNode(Node source, Element dest) {
    if (source instanceof Element) {
        Element element = (Element) source;
        if (safelist.isSafeTag(element.normalName())) {
            ElementMeta meta = createSafeElement(element);
            dest.appendChild(meta.el);
        } else
            dest.appendChild(element.shallowClone());
    } else if (source instanceof TextNode)
        dest.appendChild(new TextNode(((TextNode) source).getWholeText()));
    else if (source instanceof DataNode && safelist.isSafeTag(source.parent().normalName()))
        dest.appendChild(new DataNode(((DataNode) source).getWholeData()));
    else
        dest.appendChild(source.shallowClone());
}

private int copySafeNodes(Element source, Element dest) {
    int numDiscarded = 0;
    source.childNodes().forEach(child -> {
        if (child instanceof Element) {
            Element element = (Element) child;
            if (safelist.isSafeTag(element.normalName())) {
                copySafeElement(element, dest);
            } else
                numDiscarded++;
        } else
            numDiscarded++;
    });
    return numDiscarded;
}

private void copySafeNodesToDestination(Element source, Element dest) {
    source.childNodes().forEach(child -> copySafeNode(child, dest));
}

private void copySafeNodesToDestination(Element source, Element dest, int numDiscarded) {
    source.childNodes().forEach(child -> {
        if (child instanceof Element) {
            Element element = (Element) child;
            if (safelist.isSafeTag(element.normalName())) {
                copySafeElement(element, dest);
            } else
                numDiscarded++;
        } else
            numDiscarded++;
    });
}

public int copySafeNodes(Element source, Element dest) {
    int numDiscarded = 0;
    copySafeNodesToDestination(source, dest);
    return numDiscarded;
}