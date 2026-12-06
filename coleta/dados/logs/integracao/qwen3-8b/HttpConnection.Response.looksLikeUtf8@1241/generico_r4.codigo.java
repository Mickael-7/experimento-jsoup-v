private static boolean looksLikeUtf8(byte[] input) {
    if (input == null || input.length == 0) {
        return false;
    }

    int i = 0;
    // Check for BOM (Byte Order Mark)
    if (input.length >= 3
        && (input[0] & 0xFF) == 0xEF
        && (input[1] & 0xFF) == 0xBB
        && (input[2] & 0xFF) == 0xBF) {
        i = 3;
    }

    boolean foundNonAscii = false;
    int end;

    while (i < input.length) {
        int o = input[i] & 0xFF; // Ensure we treat bytes as unsigned
        if ((o & 0x80) == 0) {
            i++;
            continue; // ASCII
        }

        foundNonAscii = true;

        // Determine the number of bytes in the current UTF-8 sequence
        if ((o & 0xE0) == 0xC0) {
            end = i + 1;
        } else if ((o & 0xF0) == 0xE0) {
            end = i + 2;
        } else if ((o & 0xF8) == 0xF0) {
            end = i + 3;
        } else {
            return false;
        }

        // Check if the end is within the array
        if (end >= input.length) {
            return false;
        }

        // Check continuation bytes
        for (int j = i + 1; j < end; j++) {
            int c = input[j] & 0xFF;
            if ((c & 0xC0) != 0x80) {
                return false;
            }
        }

        i = end;
    }

    return foundNonAscii;
}