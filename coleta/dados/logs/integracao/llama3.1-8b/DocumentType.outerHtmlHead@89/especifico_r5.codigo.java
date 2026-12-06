@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    appendDoctypeStart(accum, out);
    appendDoctypeName(accum, out);
    appendDoctypePublicSystem(accum, out);
    appendDoctypePublicId(accum, out);
    appendDoctypeSystemId(accum, out);
    appendDoctypeInternalSubset(accum, out);
    appendDoctypeEnd(accum);
}

private void appendDoctypeStart(QuietAppendable accum, Document.OutputSettings out) {
    if (out.syntax() == Syntax.html && !has(PublicId) && !has(SystemId)) {
        // looks like a html5 doctype, go lowercase for aesthetics
        accum.append("<!doctype");
    } else {
        accum.append("<!DOCTYPE");
    }
}

private void appendDoctypeName(QuietAppendable accum, Document.OutputSettings out) {
    if (has(NameKey))
        accum.append(" ").append(attr(NameKey));
}

private void appendDoctypePublicSystem(QuietAppendable accum, Document.OutputSettings out) {
    if (has(PubSysKey))
        accum.append(" ").append(attr(PubSysKey));
}

private void appendDoctypePublicId(QuietAppendable accum, Document.OutputSettings out) {
    if (has(PublicId))
        accum.append(" \"").append(attr(PublicId)).append('"');
}

private void appendDoctypeSystemId(QuietAppendable accum, Document.OutputSettings out) {
    if (has(SystemId)) {
        String systemId = attr(SystemId);
        // system IDs can contain quotes; keep the value unchanged and use the other delimiter
        // https://www.w3.org/TR/xml/#sec-external-ent
        char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
        accum.append(' ').append(quote).append(systemId).append(quote);
    }
}

private void appendDoctypeInternalSubset(QuietAppendable accum, Document.OutputSettings out) {
    if (attributes().hasKey(InternalSubsetKey)) // only if via the xml parser; html parser will drop
        accum.append(" [").append(attr(InternalSubsetKey)).append(']');
}

private void appendDoctypeEnd(QuietAppendable accum) {
    accum.append('>');
}