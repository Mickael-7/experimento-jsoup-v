@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    appendDoctypeDeclaration(accum, out);
}

private void appendDoctypeDeclaration(QuietAppendable accum, Document.OutputSettings out) {
    if (out.syntax() == Syntax.html && !has(PublicId) && !has(SystemId)) {
        accum.append("<!doctype");
    } else {
        accum.append("<!DOCTYPE");
    }

    if (has(NameKey)) {
        accum.append(" ").append(attr(NameKey));
    }

    if (has(PubSysKey)) {
        accum.append(" ").append(attr(PubSysKey));
    }

    if (has(PublicId)) {
        accum.append(" \"").append(attr(PublicId)).append('"');
    }

    if (has(SystemId)) {
        String systemId = attr(SystemId);
        char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
        accum.append(' ').append(quote).append(systemId).append(quote);
    }

    if (attributes().hasKey(InternalSubsetKey)) {
        accum.append(" [").append(attr(InternalSubsetKey)).append(']');
    }

    accum.append('>');
}