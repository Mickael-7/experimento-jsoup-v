private static boolean looksLikeUtf8(byte[] input) {
    return detectUtf8Bom(input) || validateUtf8ContinuationBytes(input);
}

private static boolean detectUtf8Bom(byte[] input) {
    if (input.length >= 3
        && (input[0] & 0xFF) == 0xEF
        && (input[1] & 0xFF) == 0xBB
        && (input[2] & 0xFF) == 0xBF) {
        return true;
    }
    return false;
}

private static boolean validateUtf8ContinuationBytes(byte[] input) {
    int i = 0;
    boolean foundNonAscii = false;

    while (i < input.length) {
        int o = input[i];
        if ((o & 0x80) == 0) {
            i++;
            continue;
        }
        foundNonAscii = true;

        if ((o & 0xE0) == 0xC0) {
            if (i + 1 >= input.length) return false;
            i += 2;
        } else if ((o & 0xF0) == 0xE0) {
            if (i + 2 >= input.length) return false;
            i += 3;
        } else if ((o & 0xF8) == 0xF0) {
            if (i + 3 >= input.length) return false;
            i += 4;
        } else {
            return false;
        }
    }
    return foundNonAscii;
}