private ElementMeta createSafeElement(Element sourceEl) {
    Element dest = sourceEl.shallowClone();
    Attributes destAttrs = dest.attributes();
    dest.clearAttributes();

    int numDiscarded = 0;
    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (safelist.isSafeAttribute(sourceEl.normalName(), sourceEl, sourceAttr)) {
            String key = sourceAttr.getKey();
            String value = sourceAttr.getValue();

            Range.AttributeRange range = sourceAttrs.sourceRange(key);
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

private void applyEnforcedAttributes(Element element, Attributes enforcedAttrs) {
    for (Attribute enforcedAttr : enforcedAttrs) {
        String key = enforcedAttr.getKey();
        String value = enforcedAttr.getValue();
        element.attributes().put(key, value);
    }
}