/**
 * Detects charset for a regular parse, and may reuse a fully sniffed document.
 *
 * @param input the input stream to read from
 * @param charsetName the character set of input (optional)
 * @param baseUri the base URI of document, to resolve relative links against
 * @param parser the parser to use
 * @param reuseDocIfFullyRead whether to reuse the document if it's fully read
 * @return a struct containing the detected charset and the document (if fully read)
 * @throws IOException if an exception occurs whilst reading from the input stream
 */
private static CharsetDoc detectCharset(ControllableInputStream input, @Nullable String charsetName, String baseUri, Parser parser, boolean reuseDocIfFullyRead) throws IOException {
    Document doc = null;
    // read the start of the stream and look for a BOM or meta charset:
    // look for BOM - overrides any other header or input
    String bomCharset = detectCharsetFromBom(input); // resets / consumes appropriately
    if (bomCharset != null) {
        charsetName = bomCharset;
    }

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
            if (meta.hasAttr("http-equiv")) {
                foundCharset = getCharsetFromContentType(meta.attr("content"));
            }
            if (foundCharset == null && meta.hasAttr("charset")) {
                foundCharset = meta.attr("charset");
            }
            if (foundCharset != null) {
                break;
            }
        }

        // look for <?xml encoding='ISO-8859-1'?>
        if (foundCharset == null && doc.childNodeSize() > 0) {
            Node first = doc.childNode(0);
            XmlDeclaration decl = null;
            if (first instanceof XmlDeclaration) {
                decl = (XmlDeclaration) first;
            } else if (first instanceof Comment) {
                Comment comment = (Comment) first;
                if (comment.isXmlDeclaration()) {
                    decl = comment.asXmlDeclaration();
                }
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
    if (charsetName == null) {
        charsetName = defaultCharsetName;
    }
    Charset charset = charsetName.equals(defaultCharsetName) ? UTF_8 : Charset.forName(charsetName);
    return new CharsetDoc(charset, doc, input);
}

private static boolean hasBom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[4];
    input.mark(bom.length);
    //noinspection ResultOfMethodCallIgnored
    input.read(bom, 0, 4);
    input.reset();
    return bom[0] == 0x00 && bom[1] == 0x00 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE && bom[2] == 0x00 && bom[3] == 0x00; // LE
}

private static boolean hasUtf16Bom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[2];
    input.mark(bom.length);
    //noinspection ResultOfMethodCallIgnored
    input.read(bom, 0, 2);
    input.reset();
    return bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE; // LE
}

private static boolean hasUtf8Bom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[3];
    input.mark(bom.length);
    //noinspection ResultOfMethodCallIgnored
    input.read(bom, 0, 3);
    input.reset();
    return bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF;
}

private static String detectCharsetFromBom(ControllableInputStream input) throws IOException {
    if (hasBom(input)) {
        return "UTF-32";
    } else if (hasUtf16Bom(input)) {
        return "UTF-16";
    } else if (hasUtf8Bom(input)) {
        input.read(); // consume the UTF-8 BOM
        return "UTF-8";
    }
    return null;
}

private static String validateCharset(@Nullable String cs) {
    if (cs == null || cs.length() == 0) {
        return null;
    }
    cs = cs.trim().replaceAll("[\"']", "");
    try {
        if (Charset.isSupported(cs)) {
            return cs;
        }
        cs = cs.toUpperCase(Locale.ENGLISH);
        if (Charset.isSupported(cs)) {
            return cs;
        }
    } catch (IllegalCharsetNameException e) {
        // if all this charset matching fails.... we just take the default
    }
    return null;
}