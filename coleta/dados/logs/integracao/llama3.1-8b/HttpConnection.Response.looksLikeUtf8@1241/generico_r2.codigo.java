private static boolean looksLikeUtf8(byte[] input) {
    if (input.length < 3) {
        return false;
    }
    if (input[0] == (byte) 0xEF && input[1] == (byte) 0xBB && input[2] == (byte) 0xBF) {
        return true;
    }
    int i = 0;
    while (i < input.length) {
        int o = input[i];
        if ((o & 0x80) == 0) {
            i++;
            continue;
        }
        if ((o & 0xE0) == 0xC0) {
            i += 1;
        } else if ((o & 0xF0) == 0xE0) {
            i += 2;
        } else if ((o & 0xF8) == 0xF0) {
            i += 3;
        } else {
            return false;
        }
        while (i < input.length) {
            i++;
            o = input[i];
            if ((o & 0xC0) != 0x80) {
                return false;
            }
        }
    }
    return true;
}

private static final int UTF8_BOM = 0xEF0xBB0xBF;
private static final int UTF8_BOM_LENGTH = 3;

private static boolean looksLikeUtf8(byte[] input) {
    if (input.length < UTF8_BOM_LENGTH) {
        return false;
    }
    int i = 0;
    if (input[i] == (byte) 0xEF && input[i + 1] == (byte) 0xBB && input[i + 2] == (byte) 0xBF) {
        return true;
    }
    i = UTF8_BOM_LENGTH;
    while (i < input.length) {
        int o = input[i];
        if ((o & 0x80) == 0) {
            i++;
            continue;
        }
        if ((o & 0xE0) == 0xC0) {
            i += 1;
        } else if ((o & 0xF0) == 0xE0) {
            i += 2;
        } else if ((o & 0xF8) == 0xF0) {
            i += 3;
        } else {
            return false;
        }
        while (i < input.length) {
            i++;
            o = input[i];
            if ((o & 0xC0) != 0x80) {
                return false;
            }
        }
    }
    return true;
}