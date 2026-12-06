@Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    accum.append(doctypeHead(out));
}

private String doctypeHead(Document.OutputSettings out) {
    if (isHtml5(out)) {
        return doctypeHtml5();
    } else {
        return doctypeNotHtml5();
    }
}

private boolean isHtml5(Document.OutputSettings out) {
    return out.syntax() == Syntax.html && !has(PublicId) && !has(SystemId);
}

private String doctypeHtml5() {
    return "<!doctype" + (has(NameKey) ? " " + attr(NameKey) : "") + ">";
}

private String doctypeNotHtml5() {
    return "<!DOCTYPE" + (has(NameKey) ? " " + attr(NameKey) : "") + (has(PubSysKey) ? " " + attr(PubSysKey) : "") + (has(PublicId) ? " \"" + attr(PublicId) + '"' : "") + (has(SystemId) ? " " + attr(SystemId) : "") + (has(InternalSubsetKey) ? " [" + attr(InternalSubsetKey) + "]" : "") + ">";
}

private boolean has(final String attribute) {
    return !StringUtil.isBlank(attr(attribute));
}