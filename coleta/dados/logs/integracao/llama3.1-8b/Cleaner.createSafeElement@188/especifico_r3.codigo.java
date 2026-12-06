private ElementMeta createSafeElement(Element sourceEl) {
    return createSafeElement0(sourceEl);
}

private ElementMeta createSafeElement0(Element sourceEl) {
    if (sourceEl == null) {
        throw new NullPointerException("sourceEl cannot be null");
    }

    Element dest = sourceEl.shallowClone(); // reuses tag, clones attributes and preserves any user data
    String sourceTag = sourceEl.tagName();
    Attributes destAttrs = dest.attributes();
    dest.clearAttributes(); // clear all non-internal attributes, ready for safe copy

    int numDiscarded = 0;
    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
        if (safelist.isSafeAttribute(sourceTag, sourceEl, sourceAttr)) { // will keep this attr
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

private int numDiscardedAttributes(Attributes sourceAttrs, Attributes destAttrs) {
    int numDiscarded = 0;
    for (Attribute sourceAttr : sourceAttrs) {
        if (!destAttrs.contains(sourceAttr.getKey())) {
            numDiscarded++;
        }
    }
    return numDiscarded;
}

private boolean shouldCopyAttr(Attribute sourceAttr, Attributes sourceAttrs, Attributes destAttrs) {
    return safelist.isSafeAttribute(sourceAttr.getKey(), sourceAttrs, sourceAttr);
}

private boolean shouldCopyAttrIgnoreCase(Attribute sourceAttr, Attributes sourceAttrs, Attributes destAttrs) {
    return safelist.isSafeAttribute(sourceAttr.getKey(), sourceAttrs, sourceAttr) || destAttrs.contains(sourceAttr.getKey());
}

private boolean shouldCopyAttrAndValue(Attribute sourceAttr, Attributes sourceAttrs, Attributes destAttrs) {
    return safelist.isSafeAttribute(sourceAttr.getKey(), sourceAttrs, sourceAttr) && shouldCopyAttr(sourceAttr, sourceAttrs, destAttrs);
}

private void copyAttributes(Attributes sourceAttrs, Attributes destAttrs) {
    for (Attribute sourceAttr : sourceAttrs) {
        if (shouldCopyAttrAndValue(sourceAttr, sourceAttrs, destAttrs)) {
            destAttrs.put(sourceAttr.getKey(), sourceAttr.getValue());
        }
    }
}

private void copyEnforcedAttributes(Attributes sourceAttrs, Attributes destAttrs) {
    Attributes enforcedAttrs = safelist.getEnforcedAttributes(sourceAttrs.getName());
    for (Attribute enforcedAttr : enforcedAttrs) {
        destAttrs.removeIgnoreCase(enforcedAttr.getKey());
        destAttrs.put(enforcedAttr.getKey(), enforcedAttr.getValue());
    }
}

private void copyAttributesWithEnforced(Attributes sourceAttrs, Attributes destAttrs) {
    copyAttributes(sourceAttrs, destAttrs);
    copyEnforcedAttributes(sourceAttrs, destAttrs);
}

private ElementMeta createSafeElement(Element sourceEl) {
    Element dest = sourceEl.shallowClone(); // reuses tag, clones attributes and preserves any user data
    String sourceTag = sourceEl.tagName();
    Attributes destAttrs = dest.attributes();
    dest.clearAttributes(); // clear all non-internal attributes, ready for safe copy

    copyAttributesWithEnforced(sourceEl.attributes(), destAttrs);

    return new ElementMeta(dest, numDiscardedAttributes(sourceEl.attributes(), destAttrs));
}