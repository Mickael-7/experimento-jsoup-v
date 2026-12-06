private void outerHtmlHeadDoctype(QuietAppendable accum, Document.OutputSettings out) {
    if (out.syntax() == Syntax.html && !has(PublicId) && !has(SystemId)) {
        // looks like a html5 doctype, go lowercase for aesthetics
        accum.append("<!doctype");
    } else {
        accum.append("<!DOCTYPE");
    }
}

private void outerHtmlHeadName(QuietAppendable accum, Document.OutputSettings out) {
    if (has(NameKey)) {
        accum.append(" ").append(attr(NameKey));
    }
}

private void outerHtmlHeadPubSys(QuietAppendable accum, Document.OutputSettings out) {
    if (has(PubSysKey)) {
        accum.append(" ").append(attr(PubSysKey));
    }
}

private void outerHtmlHeadPublicId(QuietAppendable accum, Document.OutputSettings out) {
    if (has(PublicId)) {
        accum.append(" \"").append(attr(PublicId)).append('"');
    }
}

private void outerHtmlHeadSystemId(QuietAppendable accum, Document.OutputSettings out) {
    if (has(SystemId)) {
        String systemId = attr(SystemId);
        char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
        accum.append(' ').append(quote).append(systemId).append(quote);
    }
}

private void outerHtmlHeadInternalSubset(QuietAppendable accum, Document.OutputSettings out) {
    if (attributes().hasKey(InternalSubsetKey)) {
        accum.append(" [").append(attr(InternalSubsetKey)).append(']');
    }
}

@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    outerHtmlHeadDoctype(accum, out);
    outerHtmlHeadName(accum, out);
    outerHtmlHeadPubSys(accum, out);
    outerHtmlHeadPublicId(accum, out);
    outerHtmlHeadSystemId(accum, out);
    outerHtmlHeadInternalSubset(accum, out);
    accum.append('>');
}