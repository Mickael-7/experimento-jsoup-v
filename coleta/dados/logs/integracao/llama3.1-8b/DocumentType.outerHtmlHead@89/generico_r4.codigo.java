@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    appendDoctypeTag(accum, out);
    if (hasName()) {
        appendName(accum, out);
    }
    if (hasPubSysKey()) {
        appendPubSysKey(accum, out);
    }
    if (hasPublicId()) {
        appendPublicId(accum, out);
    }
    if (hasSystemId()) {
        appendSystemId(accum, out);
    }
    if (hasInternalSubset()) {
        appendInternalSubset(accum, out);
    }
    accum.append('>');
}

private void appendDoctypeTag(QuietAppendable accum, Document.OutputSettings out) {
    if (out.syntax() == Syntax.html && !hasPublicId() && !hasSystemId()) {
        // looks like a html5 doctype, go lowercase for aesthetics
        accum.append("<!doctype");
    } else {
        accum.append("<!DOCTYPE");
    }
}

private void appendName(QuietAppendable accum, Document.OutputSettings out) {
    if (hasName()) {
        accum.append(" ").append(attr(NameKey));
    }
}

private void appendPubSysKey(QuietAppendable accum, Document.OutputSettings out) {
    if (hasPubSysKey()) {
        accum.append(" ").append(attr(PubSysKey));
    }
}

private void appendPublicId(QuietAppendable accum, Document.OutputSettings out) {
    if (hasPublicId()) {
        accum.append(" \"").append(attr(PublicId)).append('"');
    }
}

private void appendSystemId(QuietAppendable accum, Document.OutputSettings out) {
    if (hasSystemId()) {
        String systemId = attr(SystemId);
        char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
        accum.append(' ').append(quote).append(systemId).append(quote);
    }
}

private void appendInternalSubset(QuietAppendable accum, Document.OutputSettings out) {
    if (hasInternalSubset()) {
        accum.append(" [").append(attr(InternalSubsetKey)).append(']');
    }
}

private boolean hasName() {
    return !StringUtil.isBlank(attr(NameKey));
}

private boolean hasPubSysKey() {
    return !StringUtil.isBlank(attr(PubSysKey));
}

private boolean hasPublicId() {
    return !StringUtil.isBlank(attr(PublicId));
}

private boolean hasSystemId() {
    return !StringUtil.isBlank(attr(SystemId));
}

private boolean hasInternalSubset() {
    return attributes().hasKey(InternalSubsetKey);
}