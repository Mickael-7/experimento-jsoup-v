private static boolean isUtf8Bom(byte[] input) {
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

private static boolean hasUtf8Leading(byte[] input) {
    for (int i = 0; i < input.length; i++) {
        int o = input[i];
        if ((o & 0xE0) == 0xC0) {
            return true;
        } else if ((o & 0xF0) == 0xE0) {
            return true;
        } else if ((o & 0xF8) == 0xF0) {
            return true;
        }
    }
    return false;
}

private static boolean hasUtf8Trailing(byte[] input) {
    for (int i = 0; i < input.length; i++) {
        int o = input[i];
        if ((o & 0xC0) != 0x80) {
            return false;
        }
    }
    return true;
}

private static boolean looksLikeUtf8(byte[] input) {
    if (isUtf8Bom(input)) {
        return true;
    }

    if (hasNonAscii(input)) {
        for (int i = 0; i < input.length; i++) {
            int o = input[i];
            if ((o & 0xC0) == 0x80) {
                if (hasUtf8Leading(input) && hasUtf8Trailing(input)) {
                    return true;
                }
            }
        }
    }

    return false;
}

String fixHeaderEncoding(@Nullable String val) {
    if (val == null) return val;
    // If we can't encode the string as 8859, then it couldn't have been decoded as 8859
    if (!StandardCharsets.ISO_8859_1.newEncoder().canEncode(val))
        return val;
    byte[] bytes = val.getBytes(ISO_8859_1);
    return looksLikeUtf8(bytes) ? new String(bytes, UTF_8) : val;
}