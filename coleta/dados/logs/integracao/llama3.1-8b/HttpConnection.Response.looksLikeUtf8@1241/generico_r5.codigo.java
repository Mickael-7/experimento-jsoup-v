private static boolean looksLikeUtf8(byte[] input) {
    int i = 0;
    // BOM:
    if (input.length >= 3
        && (input[0] & 0xFF) == 0xEF
        && (input[1] & 0xFF) == 0xBB
        && (input[2] & 0xFF) == 0xBF) {
        i = 3;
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
        boolean foundNonAscii = true;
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
        return true;
    }
    return false;
}

private static String fixHeaderEncoding(@Nullable String val) {
    if (val == null) {
        return val;
    }
    byte[] bytes = val.getBytes(ISO_8859_1);
    return looksLikeUtf8(bytes) ? new String(bytes, UTF_8) : val;
}