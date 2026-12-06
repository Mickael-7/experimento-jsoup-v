private static CharsetDoc detectCharset(ControllableInputStream input, @Nullable String charsetName, String baseUri, Parser parser) throws IOException {
    return detectCharset(input, charsetName, baseUri, parser, true);
}

private static CharsetDoc detectCharsetForStreamParser(ControllableInputStream input, @Nullable String charsetName, String baseUri, Parser parser) throws IOException {
    return detectCharset(input, charsetName, baseUri, parser, false);
}

private static CharsetDoc detectCharset(ControllableInputStream input, @Nullable String charsetName, String baseUri, Parser parser, boolean reuseDocIfFullyRead) throws IOException {
    CharsetDoc charsetDoc = detectCharsetFromBom(input);
    if (charsetDoc.charset != null) {
        charsetName = charsetDoc.charset.name();
    }

    if (charsetName == null) {
        int origMax = input.max();
        input.max(firstReadBufferSize);
        input.resetFullyRead(); // clear any pre-read (e.g., BOM) state before capped sniff
        input.mark(firstReadBufferSize);
        input.allowClose(false); // ignores closes during parse, in case we need to rewind
        try (Reader reader = new SimpleStreamReader(input, UTF_8)) {
            Document doc = parser.parseInput(reader, baseUri);
            input.reset();
            input.max(origMax); // reset for a full read if required
            input.allowClose(true);
            charsetDoc = detectCharsetFromMeta(doc, baseUri, parser);
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    } else {
        Validate.notEmpty(charsetName, "Must set charset arg to character set of file to parse. Set to null to attempt to detect from HTML");
    }

    if (charsetName == null) {
        charsetName = defaultCharsetName;
    }
    charsetDoc.charset = Charset.forName(charsetName);
    return charsetDoc;
}

private static CharsetDoc detectCharsetFromBom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[4];
    input.mark(bom.length);
    //noinspection ResultOfMethodCallIgnored
    input.read(bom, 0, 4);
    input.reset();

    if (bom[0] == 0x00 && bom[1] == 0x00 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE && bom[2] == 0x00 && bom[3] == 0x00) { // LE
        return new CharsetDoc(Charset.forName("UTF-32"), null, input);
    } else if (bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE) {
        return new CharsetDoc(Charset.forName("UTF-16"), null, input);
    } else if (bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
        input.read(bom, 0, 3); // consume the UTF-8 BOM
        return new CharsetDoc(Charset.forName("UTF-8"), null, input);
    }
    return null;
}

private static CharsetDoc detectCharsetFromMeta(Document doc, String baseUri, Parser parser) throws IOException {
    if (doc == null) return null;

    Elements metaElements = doc.select(metaCharset);
    String foundCharset = null; // if not found, will keep utf-8 as best attempt
    for (Element meta : metaElements) {
        if (meta.hasAttr("http-equiv"))
            foundCharset = getCharsetFromContentType(meta.attr("content"));
        if (foundCharset == null && meta.hasAttr("charset"))
            foundCharset = meta.attr("charset");
        if (foundCharset != null)
            break;
    }

    if (foundCharset == null && doc.childNodeSize() > 0) {
        Node first = doc.childNode(0);
        XmlDeclaration decl = null;
        if (first instanceof XmlDeclaration)
            decl = (XmlDeclaration) first;
        else if (first instanceof Comment) {
            Comment comment = (Comment) first;
            if (comment.isXmlDeclaration())
                decl = comment.asXmlDeclaration();
        }
        if (decl != null && decl.name().equalsIgnoreCase("xml")) {
            foundCharset = decl.attr("encoding");
        }
    }
    foundCharset = validateCharset(foundCharset);
    if (foundCharset != null && !foundCharset.equalsIgnoreCase(defaultCharsetName)) { // need to re-decode. (case-insensitive check here to match how validate works)
        foundCharset = foundCharset.trim().replaceAll("[\"']", "");
        return new CharsetDoc(Charset.forName(foundCharset), null, null);
    } else {
        return new CharsetDoc(Charset.forName(defaultCharsetName), null, null);
    }
}