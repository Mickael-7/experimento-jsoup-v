private static CharsetDoc detectCharset(ControllableInputStream input, @Nullable String charsetName, String baseUri, Parser parser, boolean reuseDocIfFullyRead) throws IOException {
    if (charsetName != null) {
        return new CharsetDoc(Charset.forName(charsetName), null, input);
    }

    Document doc = null;
    String bomCharset = detectCharsetFromBom(input);
    if (bomCharset != null) {
        charsetName = bomCharset;
    }

    if (charsetName == null) {
        int origMax = input.max();
        input.max(firstReadBufferSize);
        input.resetFullyRead(); // clear any pre-read (e.g., BOM) state before capped sniff
        input.mark(firstReadBufferSize);
        input.allowClose(false); // ignores closes during parse, in case we need to rewind

        try (Reader reader = new SimpleStreamReader(input, UTF_8)) {
            doc = parser.parseInput(reader, baseUri);
            input.reset();
            input.max(origMax); // reset for a full read if required
        } catch (UncheckedIOException e) {
            throw e.getCause();
        } finally {
            input.allowClose(true);
        }

        if (doc != null && reuseDocIfFullyRead && input.baseReadFully()) {
            input.close(); // the parser tried to close it
            return new CharsetDoc(UTF_8, doc, input);
        }
    }

    Elements metaElements = metaCharset.select(doc);
    String foundCharset = null;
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
        charsetName = foundCharset;
        doc = null;
    } else if (reuseDocIfFullyRead && input.baseReadFully()) { // keep the current parse if the caller can use a fully read doc
        input.close(); // the parser tried to close it
    } else {
        doc = null;
    }

    if (doc == null) {
        return new CharsetDoc(Charset.forName(defaultCharsetName), null, input);
    }

    return new CharsetDoc(Charset.forName(charsetName), doc, input);
}