    private static CharsetDoc detectCharset(ControllableInputStream input, @Nullable String charsetName, String baseUri, Parser parser, boolean reuseDocIfFullyRead) throws IOException {
        Document doc = null;
        String bomCharset = detectCharsetFromBom(input);
        if (bomCharset != null) {
            charsetName = bomCharset;
        }

        if (charsetName == null) {
            int origMax = input.max();
            input.max(firstReadBufferSize);
            input.resetFullyRead();
            input.mark(firstReadBufferSize);
            input.allowClose(false);
            try (Reader reader = new SimpleStreamReader(input, UTF_8)) {
                doc = parser.parseInput(reader, baseUri);
            } catch (UncheckedIOException e) {
                throw e.getCause();
            } finally {
                input.allowClose(true);
                input.reset();
                input.max(origMax);
            }

            Elements metaElements = doc.select(metaCharset);
            String foundCharset = null;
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
            if (foundCharset != null && !foundCharset.equalsIgnoreCase(defaultCharsetName)) {
                charsetName = foundCharset;
                doc = null;
            } else if (reuseDocIfFullyRead && input.baseReadFully()) {
                input.close();
            } else {
                doc = null;
            }
        } else {
            Validate.notEmpty(charsetName, "Must set charset arg to character set of file to parse. Set to null to attempt to detect from HTML");
        }

        if (charsetName == null) {
            charsetName = defaultCharsetName;
        }
        Charset charset = charsetName.equals(defaultCharsetName) ? UTF_8 : Charset.forName(charsetName);
        return new CharsetDoc(charset, doc, input);
    }