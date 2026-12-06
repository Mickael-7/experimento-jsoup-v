private boolean isSafeAttribute(String sourceTag, Element sourceEl, Attribute sourceAttr) {
    return safelist.isSafeAttribute(sourceTag, sourceEl, sourceAttr);
}

private boolean isAbsUrlAttribute(String sourceTag, String key) {
    return safelist.shouldAbsUrl(sourceTag, key);
}

private boolean needsNofollowAttribute(String sourceTag, String href) {
    return sourceTag.equals("a") && enforcedAttrs.get("rel").equals("nofollow") &&
        href != null && !href.isEmpty() && href.startsWith("http");
}

private void applyEnforcedAttributes(Element destEl, Attributes destAttrs, Attributes enforcedAttrs) {
    for (Attribute enforcedAttr : enforcedAttrs) {
        destAttrs.removeIgnoreCase(enforcedAttr.getKey());
        destAttrs.put(enforcedAttr.getKey(), enforcedAttr.getValue());
    }
    destEl.attributes().addAll(destAttrs); // re-attach, if removed in clear
}

private ElementMeta createSafeElementInternal(Element sourceEl) {
    Element dest = sourceEl.shallowClone(); // reuses tag, clones attributes and preserves any user data
    Attributes destAttrs = dest.attributes();
    dest.clearAttributes(); // clear all non-internal attributes, ready for safe copy

    int numDiscarded = 0;
    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (isSafeAttribute(sourceEl.normalName(), sourceEl, sourceAttr)) { // will keep this attr
            String key = sourceAttr.getKey();
            String value = sourceAttr.getValue();

            if (isAbsUrlAttribute(sourceEl.normalName(), key)) { // configured to make absolute urls for this key (href)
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

    applyEnforcedAttributes(dest, destAttrs, safelist.getEnforcedAttributes(sourceEl.normalName()));

    return new ElementMeta(dest, numDiscarded);
}

private ElementMeta createSafeElement(Element sourceEl) {
    ElementMeta meta = createSafeElementInternal(sourceEl);
    // special case for <a href rel=nofollow>, only apply to external links:
    if (needsNofollowAttribute(sourceEl.normalName(), sourceEl.absUrl("href"))) {
        Attributes destAttrs = meta.el.attributes();
        destAttrs.remove("rel");
    }
    return meta;
}