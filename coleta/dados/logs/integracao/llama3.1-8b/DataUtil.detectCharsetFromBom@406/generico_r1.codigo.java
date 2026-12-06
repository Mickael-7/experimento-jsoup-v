private static @Nullable String detectCharsetFromBom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[4];
    input.mark(bom.length);
    // Mark the position before reading, so we can reset to the beginning of the stream if no BOM is found.
    input.mark(bom.length);
    input.read(bom, 0, 4);
    if (input.baseReadFully()) {
        input.reset();
    } else {
        // If we didn't read the full BOM, reset the input stream to the position before reading.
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
        input.mark(bom.length); // Mark the position before reading the BOM, so we can reset to the beginning of the stream.
        input.reset();
        input.read(bom, 0, 3); // Consume the UTF-8 BOM
        return "UTF-8"; // in all Javas
    }
    return null;
}