/**
 * Creates a new, clean element, from the original dirty element, containing only attributes allowed by the safelist.
 * The original element is not modified. Only attributes from the dirty element are used.
 *
 * @param sourceEl Untrusted base element to clean.
 * @return cleaned element.
 */
private ElementMeta createSafeElement(Element sourceEl) {
    Element dest = sourceEl.shallowClone(); // reuses tag, clones attributes and preserves any user data
    String sourceTag = sourceEl.tagName();
    Attributes destAttrs = dest.attributes();
    dest.clearAttributes(); // clear all non-internal attributes, ready for safe copy

    int numDiscarded = 0;
    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (safelist.isSafeAttribute(sourceTag, sourceAttr)) { // will keep this attr
            String key = sourceAttr.getKey();
            String value = sourceAttr.getValue();

            if (safelist.shouldAbsUrl(sourceTag, key)) { // configured to make absolute urls for this key (href)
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
        destAttrs.removeIgnoreCase(enforcedAttr.getKey());
        destAttrs.put(enforcedAttr.getKey(), enforcedAttr.getValue());
    }
    dest.attributes().addAll(destAttrs); // re-attach, if removed in clear
    return new ElementMeta(dest, numDiscarded);
}

private static class ElementMeta {
    Element el;
    int numAttribsDiscarded;

    ElementMeta(Element el, int numAttribsDiscarded) {
        this.el = el;
        this.numAttribsDiscarded = numAttribsDiscarded;
    }
}

/**
 * Creates a new, clean element, from the original dirty element, containing only elements allowed by the safelist.
 * The original element is not modified. Only elements from the dirty element are used.
 *
 * @param sourceEl Untrusted base element to clean.
 * @return cleaned element.
 */
private ElementMeta createSafeElementSafeTag(Element sourceEl) {
    ElementMeta elementMeta = createSafeElement(sourceEl);
    Element dest = elementMeta.el;

    if (safelist.isSafeTag(sourceEl.normalName())) {
        dest = sourceEl.shallowClone(); // reuses tag, clones attributes and preserves any user data
    }

    return elementMeta;
}

private ElementMeta createSafeElement(Element sourceEl) {
    return createSafeElementSafeTag(sourceEl);
}