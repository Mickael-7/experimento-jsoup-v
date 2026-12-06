private static @Nullable String detectCharsetFromBom(ControllableInputStream input) throws IOException {
    int bomLength;
    byte[] bom;

    switch (input.peekBom()) {
        case UTF_16BE:
            bomLength = 2;
            bom = new byte[bomLength];
            input.read(bom);
            return "UTF-16";
        case UTF_16LE:
            bomLength = 2;
            bom = new byte[bomLength];
            input.read(bom);
            return "UTF-16";
        case UTF_32BE:
            bomLength = 4;
            bom = new byte[bomLength];
            input.read(bom);
            return "UTF-32";
        case UTF_32LE:
            bomLength = 4;
            bom = new byte[bomLength];
            input.read(bom);
            return "UTF-32";
        case UTF_8:
            bomLength = 3;
            bom = new byte[bomLength];
            input.read(bom);
            return "UTF-8";
        default:
            return null;
    }
}

private enum BOM {
    UTF_16BE((byte) 0xFE, (byte) 0xFF),
    UTF_16LE((byte) 0xFF, (byte) 0xFE),
    UTF_32BE((byte) 0xFF, (byte) 0xFE, (byte) 0x00, (byte) 0x00),
    UTF_32LE((byte) 0x00, (byte) 0x00, (byte) 0xFE, (byte) 0xFF),
    UTF_8((byte) 0xEF, (byte) 0xBB, (byte) 0xBF);

    private final byte[] bomBytes;

    BOM(byte... bytes) {
        bomBytes = bytes;
    }

    public byte[] getBomBytes() {
        return bomBytes;
    }

    public static BOM fromBomBytes(byte[] bomBytes) {
        for (BOM bom : values()) {
            if (Arrays.equals(bomBytes, bom.getBomBytes())) {
                return bom;
            }
        }
        return null;
    }
}

private int peekBom() {
    byte[] bomBytes = new byte[4];
    peek(bomBytes);
    return fromBomBytes(bomBytes) != null ? fromBomBytes(bomBytes).ordinal() : -1;
}

private void peek(byte[] bomBytes) {
    input.mark(bomBytes.length);
    input.read(bomBytes, 0, bomBytes.length);
    input.reset();
}