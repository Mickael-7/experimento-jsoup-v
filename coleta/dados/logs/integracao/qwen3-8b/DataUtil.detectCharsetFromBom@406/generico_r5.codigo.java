private static @Nullable String detectCharsetFromBom(ControllableInputStream input) throws IOException {
    return detectBom(input);
}

private static @Nullable String detectBom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[4];
    input.mark(bom.length);
    int bytesRead = input.read(bom, 0, bom.length);
    input.reset();

    if (bytesRead < 4) {
        return null;
    }

    if (isUtf32Bom(bom)) {
        return "UTF-32";
    } else if (isUtf16Bom(bom)) {
        return "UTF-16";
    } else if (isUtf8Bom(bom)) {
        return "UTF-8";
    }

    return null;
}

private static boolean isUtf32Bom(byte[] bom) {
    return (bom[0] == 0x00 && bom[1] == 0x00 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF) ||
           (bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE && bom[2] == 0x00 && bom[3] == 0x00);
}

private static boolean isUtf16Bom(byte[] bom) {
    return (bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF) ||
           (bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE);
}

private static boolean isUtf8Bom(byte[] bom) {
    return bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF;
}