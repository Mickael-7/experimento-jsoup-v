private static boolean looksLikeUtf8(byte[] input) {
    int i = 0;
    // BOM:
    if (input.length >= 3
        && (input[0] & 0xFF) == 0xEF
        && (input[1] & 0xFF) == 0xBB
        && (input[2] & 0xFF) == 0xBF) {
        i = 3;
    }

    if (hasBom(input, i)) {
        i += 3; // move past the bom
    }

    int end;
    boolean foundNonAscii = false;

    for (int j = input.length; i < j; ++i) {
        int o = input[i];
        if ((o & 0x80) == 0) {
            continue; // ASCII
        }
        foundNonAscii = true;

        // UTF-8 leading:
        if ((o & 0xE0) == 0xC0) {
            end = i + 1;
        } else if ((o & 0xF0) == 0xE0) {
            end = i + 2;
        } else if ((o & 0xF8) == 0xF0) {
            end = i + 3;
        } else {
            return false;
        }

        if (end >= input.length)
            return false;

        while (i < end) {
            i++;
            o = input[i];
            if ((o & 0xC0) != 0x80) {
                return false;
            }
        }
    }

    return foundNonAscii;
}

private static boolean hasBom(byte[] input, int offset) {
    return offset < input.length
        && (input[offset] & 0xFF) == 0xFE
        && (input[offset + 1] & 0xFF) == 0xFF;
}

private static boolean validateBom(byte[] input) {
    return input.length >= 3
        && (input[0] & 0xFF) == 0xEF
        && (input[1] & 0xFF) == 0xBB
        && (input[2] & 0xFF) == 0xBF;
}

private static boolean looksLikeUtf8(byte[] input) {
    if (validateBom(input)) {
        return true;
    }

    int i = 0;
    // ...

    // ...
}