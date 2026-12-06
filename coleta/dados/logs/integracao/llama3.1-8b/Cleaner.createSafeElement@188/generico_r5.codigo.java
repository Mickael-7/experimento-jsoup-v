private ElementMeta createSafeElement(Element sourceEl) {
    Element dest = sourceEl.shallowClone();
    Attributes destAttrs = dest.attributes();
    dest.clearAttributes();

    int numDiscarded = 0;
    for (Attribute sourceAttr : sourceEl.attributes()) {
        if (safelist.isSafeAttribute(sourceEl.normalName(), sourceEl, sourceAttr)) {
            String key = sourceAttr.getKey();
            String value = sourceAttr.getValue();
            Range.AttributeRange range = sourceEl.attributes().sourceRange(key);
            destAttrs.put(key, value);
            NodeInternals.attributeRange(destAttrs, key, range);
        } else {
            numDiscarded++;
        }
    }

    Attributes enforcedAttrs = safelist.getEnforcedAttributes(sourceEl.normalName());
    applyEnforcedAttributes(dest, enforcedAttrs);

    return new ElementMeta(dest, numDiscarded);
}

private void applyEnforcedAttributes(Element dest, Attributes enforcedAttrs) {
    for (Attribute enforcedAttr : enforcedAttrs) {
        dest.attributes().removeIgnoreCase(enforcedAttr.getKey());
        dest.attributes().put(enforcedAttr.getKey(), enforcedAttr.getValue());
    }
}