private ElementMeta createSafeElement(Element sourceEl) {
    Element dest = sourceEl.shallowClone();
    String sourceTag = sourceEl.tagName();
    Attributes destAttrs = dest.attributes();
    dest.clearAttributes();

    int numDiscarded = 0;
    Attributes sourceAttrs = sourceEl.attributes();

    for (Attribute sourceAttr : sourceAttrs) {
        if (safelist.isSafeAttribute(sourceTag, sourceEl, sourceAttr)) {
            String key = sourceAttr.getKey();
            String value = sourceAttr.getValue();

            if (safelist.shouldAbsUrl(sourceTag, key)) {
                value = sourceEl.absUrl(key);
                if (value.isEmpty()) {
                    value = sourceAttr.getValue();
                }
            }

            Range.AttributeRange range = sourceAttrs.sourceRange(key);
            destAttrs.put(key, value);
            NodeInternals.attributeRange(destAttrs, key, range);
        } else {
            numDiscarded++;
        }
    }

    Attributes enforcedAttrs = safelist.getEnforcedAttributes(sourceTag);
    if (sourceEl.nameIs("a") && enforcedAttrs.get("rel").equals("nofollow")) {
        String href = sourceEl.absUrl("href");
        if (!href.isEmpty()) {
            try {
                URL baseUrl = new URL(sourceEl.baseUri());
                URL linkUrl = new URL(href);
                String baseHost = baseUrl.getHost();
                if (!baseHost.isEmpty() && baseHost.equalsIgnoreCase(linkUrl.getHost())) {
                    enforcedAttrs.remove("rel");
                }
            } catch (MalformedURLException ignored) {}
        }
    }

    for (Attribute enforcedAttr : enforcedAttrs) {
        destAttrs.removeIgnoreCase(enforcedAttr.getKey());
        destAttrs.put(enforcedAttr.getKey(), enforcedAttr.getValue());
    }

    dest.attributes().addAll(destAttrs);
    return new ElementMeta(dest, numDiscarded);
}