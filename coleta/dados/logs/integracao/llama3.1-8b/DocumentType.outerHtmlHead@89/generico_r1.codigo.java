@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    accum.append(getDoctypeTag(out));
    accum.append(getInternalSubsetTag(out));
    accum.append('>');
}

private String getDoctypeTag(Document.OutputSettings out) {
    return getDoctypeTag(out, getPublicId(), getSystemId());
}

private String getDoctypeTag(Document.OutputSettings out, @Nullable String publicId, @Nullable String systemId) {
    if (out.syntax() == Syntax.html && !has(PublicId) && !has(SystemId)) {
        // looks like a html5 doctype, go lowercase for aesthetics
        return "<!doctype";
    } else {
        return "<!DOCTYPE";
    }
}

private String getPublicId() {
    return attr(PublicId);
}

private String getSystemId() {
    return attr(SystemId);
}

private String getInternalSubsetTag(Document.OutputSettings out) {
    if (attributes().hasKey(InternalSubsetKey)) {
        return " [" + attr(InternalSubsetKey) + ']';
    }
    return "";
}