private static boolean looksLikeUtf8(byte[] input) {
    return detectUtf8Bom(input) || validateUtf8Bytes(input);
}

private static boolean detectUtf8Bom(byte[] input) {
    if (input.length >= 3) {
        return (input[0] & 0xFF) == 0xEF &&
               (input[1] & 0xFF) == 0xBB &&
               (input[2] & 0xFF) == 0xBF;
    }
    return false;
}

private static boolean validateUtf8Bytes(byte[] input) {
    int i = 0;
    boolean foundNonAscii = false;
    int end;

    while (i < input.length) {
        int o = input[i];
        if ((o & 0x80) == 0) {
            i++;
            continue;
        }
        foundNonAscii = true;

        if ((o & 0xE0) == 0xC0) {
            end = i + 1;
        } else if ((o & 0xF0) == 0xE0) {
            end = i + 2;
        } else if ((o & 0xF8) == 0xF0) {
            end = i + 3;
        } else {
            return false;
        }

        if (end >= input.length) {
            return false;
        }

        for (int j = i + 1; j < end; j++) {
            if ((input[j] & 0xC0) != 0x80) {
                return false;
            }
        }

        i = end;
    }

    return foundNonAscii;
}