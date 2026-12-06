@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    String doctypeName = name();
    String doctypePublicId = publicId();
    String doctypeSystemId = systemId();

    String doctypeTag = out.syntax() == Syntax.html && !has(PublicId) && !has(SystemId)
            ? "<!doctype"
            : "<!DOCTYPE";

    if (doctypeName != null) {
        accum.append(doctypeTag).append(' ').append(doctypeName);
    }

    if (doctypePublicId != null || doctypeSystemId != null) {
        accum.append(' ').append(getPubSysKey(out));

        if (doctypePublicId != null) {
            accum.append(' ').append(getPublicId(doctypePublicId));
        }

        if (doctypeSystemId != null) {
            accum.append(' ').append(getSystemId(doctypeSystemId));
        }
    }

    if (attributes().hasKey(InternalSubsetKey)) {
        accum.append(' ').append("[").append(attr(InternalSubsetKey)).append(']');
    }

    accum.append('>');
}

private String getPubSysKey(Document.OutputSettings out) {
    return has(PubSysKey) ? attr(PubSysKey) : out.syntax() == Syntax.html ? SYSTEM_KEY : PUBLIC_KEY;
}

private String getPublicId(String publicId) {
    return "\"" + publicId + "\"";
}

private String getSystemId(String systemId) {
    char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
    return quote + systemId + quote;
}