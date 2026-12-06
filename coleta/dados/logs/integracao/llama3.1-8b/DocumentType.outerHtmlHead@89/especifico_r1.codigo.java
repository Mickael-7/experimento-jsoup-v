/**
 * Append the outer HTML head of this doctype to the given appendable.
 *
 * @param accum the appendable to append to
 * @param out the output settings
 */
@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    if (isHtml5(out)) {
        accum.append("<!doctype");
    } else {
        accum.append("<!DOCTYPE");
    }
    appendName(accum, out);
    appendPubSysKey(accum, out);
    appendPublicId(accum, out);
    appendSystemId(accum, out);
    appendInternalSubset(accum, out);
    accum.append('>');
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

private boolean isHtml5(Document.OutputSettings out) {
    return out.syntax() == Syntax.html && !hasPublicId() && !hasSystemId();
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