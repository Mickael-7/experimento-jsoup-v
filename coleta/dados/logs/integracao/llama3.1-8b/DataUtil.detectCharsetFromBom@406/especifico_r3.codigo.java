private static @Nullable String detectCharsetFromBom(ControllableInputStream input) throws IOException {
    return detectCharsetFromBom(input, false);
}

private static @Nullable String detectCharsetFromBom(ControllableInputStream input, boolean consume) throws IOException {
    byte[] bom = new byte[4];
    if (consume) {
        input.mark(bom.length);
        //noinspection ResultOfMethodCallIgnored
        input.read(bom, 0, 4);
        input.reset();
    }

    // 16 and 32 decoders consume the BOM to determine be/le; utf-8 should be consumed here
    if (bom[0] == 0x00 && bom[1] == 0x00 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE && bom[2] == 0x00 && bom[3] == 0x00) { // LE
        return "UTF-32"; // and I hope it's on your system
    } else if (bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE) {
        return "UTF-16"; // in all Javas
    } else if (bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
        if (consume) {
            input.read(bom, 0, 3); // consume the UTF-8 BOM
        }
        return "UTF-8"; // in all Javas
    }
    return null;
}

private static final Pattern bomPattern = Pattern.compile("(?i)^\\x00\\x00\\xfe\\xff|^\\xff\\xfe\\x00\\x00|^\\xef\\xbb\\xbf");

private static @Nullable String detectCharsetFromBom(ControllableInputStream input) throws IOException {
    final ByteBuffer buffer = ControllableInputStream.fillBuffer(input, 4);
    if (buffer == null) return null;
    final byte[] bom = new byte[4];
    buffer.get(bom);
    buffer.flip();
    return validateCharsetFromBom(bom);
}

private static @Nullable String validateCharsetFromBom(byte[] bom) {
    String bomStr = StringUtil.charsetString(bom);
    Matcher m = bomPattern.matcher(bomStr);
    if (m.matches()) {
        if (m.group(0).equals(bomStr)) {
            return "UTF-32";
        } else if (m.group(1).equals(bomStr)) {
            return "UTF-16";
        } else {
            return "UTF-8";
        }
    }
    return null;
}