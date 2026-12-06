private static boolean isBom(byte[] input) {
    return input.length >= 3
        && (input[0] & 0xFF) == 0xEF
        && (input[1] & 0xFF) == 0xBB
        && (input[2] & 0xFF) == 0xBF;
}

private static boolean hasNonAscii(byte[] input) {
    for (int i = 0; i < input.length; i++) {
        int o = input[i];
        if ((o & 0x80) == 0) {
            continue; // ASCII
        }
        return true;
    }
    return false;
}

private static boolean isUtf8Leading(byte[] input) {
    for (int i = 0; i < input.length; i++) {
        int o = input[i];
        if ((o & 0xE0) == 0xC0) {
            return i + 1 < input.length;
        } else if ((o & 0xF0) == 0xE0) {
            return i + 2 < input.length;
        } else if ((o & 0xF8) == 0xF0) {
            return i + 3 < input.length;
        } else {
            return false;
        }
    }
    return false;
}

private static boolean isUtf8Continuation(byte[] input) {
    for (int i = 0; i < input.length; i++) {
        int o = input[i];
        if ((o & 0xC0) != 0x80) {
            return false;
        }
    }
    return true;
}

private static boolean looksLikeUtf8(byte[] input) {
    if (isBom(input)) {
        return true;
    }

    if (hasNonAscii(input)) {
        for (int i = 0; i < input.length; i++) {
            int o = input[i];
            if (isUtf8Leading(input)) {
                return isUtf8Continuation(input);
            } else {
                return false;
            }
        }
    }

    return false;
}