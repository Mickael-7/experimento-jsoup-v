package org.jsoup.nodes;

import org.jsoup.internal.QuietAppendable;
import org.jsoup.internal.StringUtil;
import org.jsoup.helper.Validate;
import org.jsoup.nodes.Document.OutputSettings.Syntax;
import org.jspecify.annotations.Nullable;


/**
 * A {@code <!DOCTYPE>} node.
 */
public class DocumentType extends LeafNode {
    // todo needs a bit of a chunky cleanup. this level of detail isn't needed
    public static final String PUBLIC_KEY = "PUBLIC";
    public static final String SYSTEM_KEY = "SYSTEM";
    private static final String NameKey = "name";
    private static final String PubSysKey = "pubSysKey"; // PUBLIC or SYSTEM
    private static final String PublicId = "publicId";
    private static final String SystemId = "systemId";
    private static final String InternalSubsetKey = Attributes.internalKey("doctypeInternalSubset");

    /**
     * Create a new doctype element.
     * @param name the doctype's name
     * @param publicId the doctype's public ID
     * @param systemId the doctype's system ID
     */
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

    /**
     Sets the raw XML internal subset for serialization.
     @param value the internal subset contents
     */
    public void setInternalSubset(String value) {
        attributes().put(InternalSubsetKey, value);
    }

    private void updatePubSyskey() {
        if (has(PublicId)) {
            attributes().add(PubSysKey, PUBLIC_KEY);
        } else if (has(SystemId))
            attributes().add(PubSysKey, SYSTEM_KEY);
    }

    /**
     * Get this doctype's name (when set, or empty string)
     * @return doctype name
     */
    public String name() {
        return attr(NameKey);
    }

    /**
     * Get this doctype's Public ID (when set, or empty string)
     * @return doctype Public ID
     */
    public String publicId() {
        return attr(PublicId);
    }

    /**
     * Get this doctype's System ID (when set, or empty string)
     * @return doctype System ID
     */
    public String systemId() {
        return attr(SystemId);
    }

    @Override
    public String nodeName() {
        return "#doctype";
    }

    @Override
void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    String doctypeName = attr(NameKey);
    String publicId = attr(PublicId);
    String systemId = attr(SystemId);
    String pubSysKey = attr(PubSysKey);
    String internalSubset = attr(InternalSubsetKey);

    if (out.syntax() == Syntax.html && !has(PublicId) && !has(SystemId)) {
        // looks like a html5 doctype, go lowercase for aesthetics
        accum.append("<!doctype");
    } else {
        accum.append("<!DOCTYPE");
    }

    appendAttribute(accum, doctypeName, NameKey);
    appendAttribute(accum, pubSysKey, PubSysKey);
    appendPublicId(accum, publicId);
    appendSystemId(accum, systemId);
    appendInternalSubset(accum, internalSubset);

    accum.append('>');
}

    private void appendAttribute(QuietAppendable accum, @Nullable String value, String attributeName) {
    if (!StringUtil.isBlank(value)) {
        accum.append(" ").append(attributeName).append(" \"").append(value).append('"');
    }
}

    private void appendPublicId(QuietAppendable accum, @Nullable String publicId) {
    if (!StringUtil.isBlank(publicId)) {
        accum.append(" \"").append(publicId).append('"');
    }
}

    private void appendSystemId(QuietAppendable accum, @Nullable String systemId) {
    if (!StringUtil.isBlank(systemId)) {
        char quote = systemId.indexOf('"') >= 0 ? '\'' : '"';
        accum.append(' ').append(quote).append(systemId).append(quote);
    }
}

    private void appendInternalSubset(QuietAppendable accum, @Nullable String internalSubset) {
    if (!StringUtil.isBlank(internalSubset)) {
        accum.append(" [").append(internalSubset).append(']');
    }
}


    private boolean has(final String attribute) {
        return !StringUtil.isBlank(attr(attribute));
    }
}
