@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    appendDoctypeDeclaration(accum, out);
}

private void appendDoctypeDeclaration(QuietAppendable accum, Document.OutputSettings out) {
    if (out.syntax() == Syntax.html && !hasPublicId() && !hasSystemId()) {
        accum.append("<!doctype");
    } else {
        accum.append("<!DOCTYPE");
    }

    if (hasName()) {
        accum.append(" ").append(name());
    }

    if (hasPubSysKey()) {
        accum.append(" ").append(pubSysKey());
    }

    if (hasPublicId()) {
        accum.append(" \"").append(publicId()).append('"');
    } else if (hasSystemId()) {
        String systemId = systemId();
        char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
        accum.append(' ').append(quote).append(systemId).append(quote);
    }

    if (hasInternalSubset()) {
        accum.append(" [").append(internalSubset()).append(']');
    }

    accum.append('>');
}

private boolean hasPublicId() {
    return !StringUtil.isBlank(publicId());
}

private boolean hasSystemId() {
    return !StringUtil.isBlank(systemId());
}

private boolean hasName() {
    return !StringUtil.isBlank(name());
}

private boolean hasPubSysKey() {
    return !StringUtil.isBlank(pubSysKey());
}

private boolean hasInternalSubset() {
    return attributes().hasKey(InternalSubsetKey);
}