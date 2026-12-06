private int copySafeNodes(Element source, Element dest) {
    // Extrair Função
    int numDiscarded = copySafeNodesHelper(source, dest);
    return numDiscarded;
}

// Extrair Função
private int copySafeNodesHelper(Element source, Element dest) {
    // Decompor Condicional
    boolean isSafeSource = isSafeElement(source);
    if (!isSafeSource) {
        return 1;
    }

    // Decompor Condicional
    boolean isSafeDest = isSafeElement(dest);
    if (!isSafeDest) {
        return 1;
    }

    // Substituir Condicional Aninhada por Cláusulas de Guarda
    return copySafeNodesInner(source, dest);
}

// Extrair Função
private int copySafeNodesInner(Element source, Element dest) {
    // Decompor Condicional
    if (source instanceof Element) {
        Element sourceEl = (Element) source;

        // Extrair Função
        if (safelist.isSafeTag(sourceEl.normalName())) {
            // Substituir Condicional Aninhada por Cláusulas de Guarda
            ElementMeta meta = createSafeElement(sourceEl);
            Element destChild = meta.el;
            dest.appendChild(destChild);

            return meta.numAttribsDiscarded + copySafeNodesInner(destChild, dest);
        } else {
            return 1 + copySafeNodesInner(source, dest);
        }
    } else if (source instanceof TextNode) {
        TextNode sourceText = (TextNode) source;
        TextNode destText = new TextNode(sourceText.getWholeText());
        dest.appendChild(destText);
        return 0 + copySafeNodesInner(dest, dest);
    } else if (source instanceof DataNode && safelist.isSafeTag(source.parent().normalName())) {
        DataNode sourceData = (DataNode) source;
        DataNode destData = new DataNode(sourceData.getWholeData());
        dest.appendChild(destData);
        return 0 + copySafeNodesInner(dest, dest);
    } else {
        return 1 + copySafeNodesInner(source, dest);
    }
}

// Extrair Função
private boolean isSafeElement(Element element) {
    return safelist.isSafeTag(element.normalName());
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
private ElementMeta createSafeElement(Element sourceEl) {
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