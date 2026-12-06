@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    outputDocTypeHeader(accum, out, has(PublicId) || has(SystemId));
    if (has(NameKey))
        accum.append(" ").append(attr(NameKey));
    if (has(PubSysKey))
        accum.append(" ").append(attr(PubSysKey));
    outputPublicId(accum, out, has(PublicId));
    outputSystemId(accum, out, has(SystemId));
    if (attributes().hasKey(InternalSubsetKey)) // only if via the xml parser; html parser will drop
        accum.append(" [").append(attr(InternalSubsetKey)).append(']');
    accum.append('>');
}

private void outputDocTypeHeader(QuietAppendable accum, Document.OutputSettings out, boolean hasPubSys) {
    if (out.syntax() == Syntax.html && !hasPubSys) {
        // looks like a html5 doctype, go lowercase for aesthetics
        accum.append("<!doctype");
    } else {
        accum.append("<!DOCTYPE");
    }
}

private void outputPublicId(QuietAppendable accum, Document.OutputSettings out, boolean hasPublicId) {
    if (hasPublicId)
        accum.append(" \"").append(attr(PublicId)).append('"');
}

private void outputSystemId(QuietAppendable accum, Document.OutputSettings out, boolean hasSystemId) {
    if (hasSystemId) {
        String systemId = attr(SystemId);
        // system IDs can contain quotes; keep the value unchanged and use the other delimiter
        // https://www.w3.org/TR/xml/#sec-external-ent
        char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
        accum.append(' ').append(quote).append(systemId).append(quote);
    }
}