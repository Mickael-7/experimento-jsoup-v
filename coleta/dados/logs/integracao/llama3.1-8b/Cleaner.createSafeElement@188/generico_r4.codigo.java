private ElementMeta createSafeElement(Element sourceEl) {
    ElementMeta meta = new ElementMeta(sourceEl.shallowClone(), 0);
    Attributes destAttrs = meta.el.attributes();
    destAttrs.clear();

    int numDiscarded = copySafeAttributes(sourceEl, destAttrs);
    meta.numAttribsDiscarded = numDiscarded;

    // apply enforced attributes case-insensitively
    Attributes enforcedAttrs = safelist.getEnforcedAttributes(sourceEl.normalName());
    for (Attribute enforcedAttr : enforcedAttrs) {
        destAttrs.removeIgnoreCase(enforcedAttr.getKey());
        destAttrs.put(enforcedAttr.getKey(), enforcedAttr.getValue());
    }
    meta.el.attributes().addAll(destAttrs);

    return meta;
}

private int copySafeAttributes(Element sourceEl, Attributes destAttrs) {
    int numDiscarded = 0;
    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (safelist.isSafeAttribute(sourceEl.normalName(), sourceEl, sourceAttr)) {
            String key = sourceAttr.getKey();
            String value = sourceAttr.getValue();

            if (safelist.shouldAbsUrl(sourceEl.normalName(), key)) {
                value = sourceEl.absUrl(key);
                if (value.isEmpty()) // could not be made abs; leave as-is to allow custom unknown protocols
                    value = sourceAttr.getValue();
            }
            destAttrs.put(key, value);
        } else
            numDiscarded++;
    }
    return numDiscarded;
}