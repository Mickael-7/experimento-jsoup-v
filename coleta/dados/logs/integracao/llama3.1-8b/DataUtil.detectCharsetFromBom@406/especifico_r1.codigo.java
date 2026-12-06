private static final String UTF_32 = "UTF-32";
private static final String UTF_16 = "UTF-16";

private static boolean isUtf32Bom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[4];
    input.mark(bom.length);
    //noinspection ResultOfMethodCallIgnored
    input.read(bom, 0, 4);
    input.reset();
    return bom[0] == 0x00 && bom[1] == 0x00 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF ||
           bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE && bom[2] == 0x00 && bom[3] == 0x00;
}

private static boolean isUtf16Bom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[4];
    input.mark(bom.length);
    //noinspection ResultOfMethodCallIgnored
    input.read(bom, 0, 4);
    input.reset();
    return bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF ||
           bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE;
}

private static boolean isUtf8Bom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[4];
    input.mark(bom.length);
    //noinspection ResultOfMethodCallIgnored
    input.read(bom, 0, 4);
    input.reset();
    return bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF;
}

private static @Nullable String detectCharsetFromBom(ControllableInputStream input) throws IOException {
    if (isUtf32Bom(input)) return UTF_32;
    if (isUtf16Bom(input)) return UTF_16;
    if (isUtf8Bom(input)) {
        input.read(new byte[3]); // consume the UTF-8 BOM
        return "UTF-8";
    }
    return null;
}