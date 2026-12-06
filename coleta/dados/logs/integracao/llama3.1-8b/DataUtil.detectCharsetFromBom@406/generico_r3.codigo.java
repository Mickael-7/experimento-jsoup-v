private static @Nullable String detectCharsetFromBom(ControllableInputStream input) throws IOException {
    byte[] bom = new byte[4];
    input.mark(bom.length);
    //noinspection ResultOfMethodCallIgnored
    input.read(bom, 0, 4);

    if (input.baseReadFully()) {
        input.reset();
        return null;
    }

    if (bom[0] == 0x00 && bom[1] == 0x00 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE && bom[2] == 0x00 && bom[3] == 0x00) { // LE
        return "UTF-32"; // and I hope it's on your system
    } else if (bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF || // BE
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE) {
        return "UTF-16"; // in all Javas
    } else if (bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
        input.mark(bom.length);
        input.reset();
        return "UTF-8"; // in all Javas
    }
    input.reset();
    return null;
}

private static boolean baseReadFully(ControllableInputStream input) {
    try {
        input.baseReadFully();
        return true;
    } catch (IOException e) {
        return false;
    }
}

private static void reset(ControllableInputStream input) {
    input.reset();
}