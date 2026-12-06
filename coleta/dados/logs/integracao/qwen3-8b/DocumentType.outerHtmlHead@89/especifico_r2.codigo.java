package org.jsoup.nodes;

import org.jsoup.internal.QuietAppendable;
import org.jsoup.internal.StringUtil;
import org.jsoup.helper.Validate;
import org.jsoup.nodes.Document.OutputSettings.Syntax;
import org.jspecify.annotations.Nullable;

public class DocumentType extends LeafNode {
    public static final String PUBLIC_KEY = "PUBLIC";
    public static final String SYSTEM_KEY = "SYSTEM";
    private static final String NameKey = "name";
    private static final String PubSysKey = "pubSysKey"; // PUBLIC or SYSTEM
    private static final String PublicId = "publicId";
    private static final String SystemId = "systemId";
    private static final String InternalSubsetKey = Attributes.internalKey("doctypeInternalSubset");

    public DocumentType(String name, String publicId, String systemId) {
        super(name);
        Validate.notNull(publicId);
        Validate.notNull(systemId);
        attributes()
            .add(NameKey, name)
            .add(PublicId, publicId)
            .add(SystemId, systemId);
        updatePubSyskey();
    }

    public void setPubSysKey(@Nullable String value) {
        if (value != null)
            attr(PubSysKey, value);
    }

    public void setInternalSubset(String value) {
        attributes().put(InternalSubsetKey, value);
    }

    private void updatePubSyskey() {
        if (has(PublicId)) {
            attributes().add(PubSysKey, PUBLIC_KEY);
        } else if (has(SystemId)) {
            attributes().add(PubSysKey, SYSTEM_KEY);
        }
    }

    public String name() {
        return attr(NameKey);
    }

    public String publicId() {
        return attr(PublicId);
    }

    public String systemId() {
        return attr(SystemId);
    }

    @Override
    public String nodeName() {
        return "#doctype";
    }

    @Override
    void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
        appendDoctypeStart(accum, out);
        appendName(accum);
        appendPubSys(accum);
        appendPublicId(accum);
        appendSystemId(accum);
        appendInternalSubset(accum);
        appendDoctypeEnd(accum);
    }

    private void appendDoctypeStart(QuietAppendable accum, Document.OutputSettings out) {
        if (out.syntax() == Syntax.html && !has(PublicId) && !has(SystemId)) {
            accum.append("<!doctype");
        } else {
            accum.append("<!DOCTYPE");
        }
    }

    private void appendName(QuietAppendable accum) {
        if (has(NameKey)) {
            accum.append(" ").append(attr(NameKey));
        }
    }

    private void appendPubSys(QuietAppendable accum) {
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

    private void appendDoctypeEnd(QuietAppendable accum) {
        accum.append('>');
    }

    private boolean has(final String attribute) {
        return !StringUtil.isBlank(attr(attribute));
    }
}