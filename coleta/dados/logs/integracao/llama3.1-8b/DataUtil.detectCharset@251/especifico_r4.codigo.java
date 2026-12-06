private static CharsetDoc detectCharsetInternal(ControllableInputStream input, @Nullable String charsetName, String baseUri, Parser parser, boolean reuseDocIfFullyRead) throws IOException {
    Document doc = null;
    // read the start of the stream and look for a BOM or meta charset:
    // look for BOM - overrides any other header or input
    String bomCharset = detectCharsetFromBom(input); // resets / consumes appropriately
    if (bomCharset != null)
        charsetName = bomCharset;

    if (charsetName == null) { // read ahead and determine from meta. safe first parse as UTF-8
        int origMax = input.max();
        input.max(firstReadBufferSize);
        input.resetFullyRead(); // clear any pre-read (e.g., BOM) state before capped sniff
        input.mark(firstReadBufferSize);
        input.allowClose(false); // ignores closes during parse, in case we need to rewind
        try (Reader reader = new SimpleStreamReader(input, UTF_8)) { // input is currently capped to firstReadBufferSize
            doc = parser.parseInput(reader, baseUri);
            input.reset();
            input.max(origMax); // reset for a full read if required
        } catch (UncheckedIOException e) {
            throw e.getCause();
        } finally {
            input.allowClose(true);
        }

        // look for <meta http-equiv="Content-Type" content="text/html;charset=gb2312"> or HTML5 <meta charset="gb2312">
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

        // look for <?xml encoding='ISO-8859-1'?>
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
    } else { // specified by content type header (or by user on file load)
        Validate.notEmpty(charsetName, "Must set charset arg to character set of file to parse. Set to null to attempt to detect from HTML");
    }

    // finally: prepare the return struct
    if (charsetName == null)
        charsetName = defaultCharsetName;
    Charset charset = charsetName.equals(defaultCharsetName) ? UTF_8 : Charset.forName(charsetName);
    return new CharsetDoc(charset, doc, input);
}

public static CharsetDoc detectCharset(ControllableInputStream input, @Nullable String charsetName, String baseUri, Parser parser) throws IOException {
    return detectCharsetInternal(input, charsetName, baseUri, parser, true);
}

public static CharsetDoc detectCharsetForStreamParser(ControllableInputStream input, @Nullable String charsetName, String baseUri, Parser parser) throws IOException {
    return detectCharsetInternal(input, charsetName, baseUri, parser, false);
}

private static Document parseInputStreamInternal(CharsetDoc charsetDoc, String baseUri, Parser parser) throws IOException {
    // if doc != null it was fully parsed during charset detection; so just return that
    if (charsetDoc.doc != null)
        return charsetDoc.doc;

    final InputStream input = charsetDoc.input;
    Validate.notNull(input);
    final Document doc;
    final Charset charset = charsetDoc.charset;
    try (Reader reader = new SimpleStreamReader(input, charset)) {
        try {
            doc = parser.parseInput(reader, baseUri);
        } catch (UncheckedIOException e) {
            // io exception when parsing (not seen before because reading the stream as we go)
            throw e.getCause();
        }
        doc.outputSettings().charset(charset);
        if (!charset.canEncode()) {
            // some charsets can read but not encode; switch to an encodable charset and update the meta el
            doc.charset(UTF_8);
        }
    }
    return doc;
}

public static Document parseInputStream(CharsetDoc charsetDoc, String baseUri, Parser parser) throws IOException {
    return parseInputStreamInternal(charsetDoc, baseUri, parser);
}

private static @Nullable String detectCharsetFromBomInternal(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[4];
    input.mark(bom.length);
    //noinspection ResultOfMethodCallIgnored
    input.read(bom, 0, 4);
    input.reset();

    // 16 and 32 decoders consume the BOM to determine be/le; utf-8 should be consumed here
    if (bom[0] == 0x00 && bom[1] == 0x00 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE && bom[2] == 0x00 && bom[3] == 0x00) { // LE
        return "UTF-32"; // and I hope it's on your system
    } else if (bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE) {
        return "UTF-16"; // in all Javas
    } else if (bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
        input.read(bom, 0, 3); // consume the UTF-8 BOM
        return "UTF-8"; // in all Javas
    }
    return null;
}

public static @Nullable String detectCharsetFromBom(ControllableInputStream input) throws IOException {
    return detectCharsetFromBomInternal(input);
}