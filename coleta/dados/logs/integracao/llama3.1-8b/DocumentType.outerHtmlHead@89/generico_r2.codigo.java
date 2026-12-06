@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    String doctypeName = attr(NameKey);
    String publicId = attr(PublicId);
    String systemId = attr(SystemId);
    String pubSysKey = attr(PubSysKey);
    String internalSubset = attr(InternalSubsetKey);

    if (out.syntax() == Syntax.html && !has(PublicId) && !has(SystemId)) {
        // looks like a html5 doctype, go lowercase for aesthetics
        accum.append("<!doctype");
    } else {
        accum.append("<!DOCTYPE");
    }

    appendAttribute(accum, doctypeName, NameKey);
    appendAttribute(accum, pubSysKey, PubSysKey);
    appendPublicId(accum, publicId);
    appendSystemId(accum, systemId);
    appendInternalSubset(accum, internalSubset);

    accum.append('>');
}

private void appendAttribute(QuietAppendable accum, @Nullable String value, String attributeName) {
    if (!StringUtil.isBlank(value)) {
        accum.append(" ").append(attributeName).append(" \"").append(value).append('"');
    }
}

private void appendPublicId(QuietAppendable accum, @Nullable String publicId) {
    if (!StringUtil.isBlank(publicId)) {
        accum.append(" \"").append(publicId).append('"');
    }
}

private void appendSystemId(QuietAppendable accum, @Nullable String systemId) {
    if (!StringUtil.isBlank(systemId)) {
        char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
        accum.append(' ').append(quote).append(systemId).append(quote);
    }
}

private void appendInternalSubset(QuietAppendable accum, @Nullable String internalSubset) {
    if (!StringUtil.isBlank(internalSubset)) {
        accum.append(" [").append(internalSubset).append(']');
    }
}