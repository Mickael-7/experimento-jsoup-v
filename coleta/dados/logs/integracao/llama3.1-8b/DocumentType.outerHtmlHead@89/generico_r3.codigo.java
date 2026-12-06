@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    if (out.syntax() == Syntax.html) {
        accum.append(html5Doctype(accum, out));
    } else {
        accum.append(htmlDoctype(accum, out));
    }
}

private void appendName(QuietAppendable accum) {
    if (has(NameKey)) {
        accum.append(" ").append(attr(NameKey));
    }
}

private void appendPubSysKey(QuietAppendable accum) {
    if (has(PubSysKey)) {
        accum.append(" ").append(attr(PubSysKey));
    }
}

private void appendPublicId(QuietAppendable accum) {
    if (has(PublicId)) {
        accum.append(" \"").append(attr(PublicId)).append('"');
    }
}

private void appendSystemId(QuietAppendable accum) {
    if (has(SystemId)) {
        String systemId = attr(SystemId);
        char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
        accum.append(' ').append(quote).append(systemId).append(quote);
    }
}

private void appendInternalSubset(QuietAppendable accum) {
    if (attributes().hasKey(InternalSubsetKey)) {
        accum.append(" [").append(attr(InternalSubsetKey)).append(']');
    }
}

private String html5Doctype(QuietAppendable accum, Document.OutputSettings out) {
    accum.append("<!doctype");
    appendName(accum);
    appendPubSysKey(accum);
    appendPublicId(accum);
    appendSystemId(accum);
    appendInternalSubset(accum);
    accum.append('>');
    return accum.toString();
}

private String htmlDoctype(QuietAppendable accum, Document.OutputSettings out) {
    accum.append("<!DOCTYPE");
    appendName(accum);
    appendPubSysKey(accum);
    appendPublicId(accum);
    appendSystemId(accum);
    appendInternalSubset(accum);
    accum.append('>');
    return accum.toString();
}