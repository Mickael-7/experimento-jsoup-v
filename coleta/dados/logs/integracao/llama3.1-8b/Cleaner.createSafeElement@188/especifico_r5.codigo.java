private ElementMeta createSafeElement(Element sourceEl) {
    ElementMeta meta = new ElementMeta(sourceEl.shallowClone(), 0);
    meta.el.clearAttributes(); // clear all non-internal attributes, ready for safe copy

    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (safelist.isSafeAttribute(sourceEl.normalName(), sourceEl, sourceAttr)) { // will keep this attr
            String key = sourceAttr.getKey();
            String value = sourceAttr.getValue();

            if (safelist.shouldAbsUrl(sourceEl.normalName(), key)) { // configured to make absolute urls for this key (href)
                value = sourceEl.absUrl(key);
                if (value.isEmpty()) // could not be made abs; leave as-is to allow custom unknown protocols
                    value = sourceAttr.getValue();
            }
            Range.AttributeRange range = sourceAttrs.sourceRange(key);
            meta.el.attributes().put(key, value);
            NodeInternals.attributeRange(meta.el.attributes(), key, range);
        } else
            meta.numAttribsDiscarded++;
    }

    Attributes enforcedAttrs = safelist.getEnforcedAttributes(sourceEl.normalName());
    // special case for <a href rel=nofollow>, only apply to external links:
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

    // apply enforced attributes case-insensitively, so a preserved-case source attr is canonicalized to the enforced key
    for (Attribute enforcedAttr : enforcedAttrs) {
        meta.el.attributes().removeIgnoreCase(enforcedAttr.getKey());
        meta.el.attributes().put(enforcedAttr.getKey(), enforcedAttr.getValue());
    }
    meta.el.attributes().addAll(meta.el.attributes()); // re-attach, if removed in clear
    return meta;
}

private int discardUnsafeElement(Element sourceEl) {
    return safelist.isSafeTag(sourceEl.normalName()) ? 0 : 1;
}

private int discardUnsafeAttribute(Element sourceEl) {
    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (!safelist.isSafeAttribute(sourceEl.normalName(), sourceEl, sourceAttr)) {
            sourceAttrs.remove(sourceAttr.getKey());
            return 1;
        }
    }
    return 0;
}

private int discardEnforcedAttributes(Element sourceEl) {
    Attributes enforcedAttrs = safelist.getEnforcedAttributes(sourceEl.normalName());
    for (Attribute enforcedAttr : enforcedAttrs) {
        sourceEl.attributes().removeIgnoreCase(enforcedAttr.getKey());
    }
    return enforcedAttrs.size();
}

private int discardAbsoluteUrls(Element sourceEl) {
    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (safelist.shouldAbsUrl(sourceEl.normalName(), sourceAttr.getKey())) {
            sourceAttrs.remove(sourceAttr.getKey());
        }
    }
    return 0;
}

private int copySafeNodes(Element source, Element dest) {
    CleaningVisitor cleaningVisitor = new CleaningVisitor(source, dest);
    cleaningVisitor.traverse(source);
    return cleaningVisitor.numDiscarded;
}

private ElementMeta createSafeElementWithCopy(Element sourceEl) {
    ElementMeta meta = new ElementMeta(sourceEl.shallowClone(), 0);
    meta.el.clearAttributes(); // clear all non-internal attributes, ready for safe copy

    int numDiscarded = discardUnsafeElement(sourceEl) + discardUnsafeAttribute(sourceEl) + discardEnforcedAttributes(sourceEl) + discardAbsoluteUrls(sourceEl);

    return new ElementMeta(meta.el, numDiscarded);
}

private ElementMeta createSafeElement(Element sourceEl) {
    return createSafeElementWithCopy(sourceEl);
}

private int copySafeNodes(Element source, Element dest) {
    ElementMeta meta = createSafeElementWithCopy(source);
    dest.appendChild(meta.el);
    return meta.numAttribsDiscarded;
}