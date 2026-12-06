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

/**
 * Tests if a byte array appears to be a valid UTF-8 encoded string.
 * <p>
 * UTF-8 is a variable-length encoding that can encode all Unicode characters in a single byte, two bytes, three bytes,
 * or four bytes. This method checks for the presence of the UTF-8 BOM (byte order mark) and verifies that the encoded
 * bytes match the UTF-8 encoding rules. If the bytes appear to be a valid UTF-8 encoded string, this method returns
 * true; otherwise, it returns false.
 * <p>
 * Note that this method does not attempt to decode the bytes as a UTF-8 encoded string. It only checks whether the
 * bytes appear to be a valid UTF-8 encoded string.
 * @param input the byte array to check
 * @return true if the byte array appears to be a valid UTF-8 encoded string; false otherwise
 */
public static boolean looksLikeUtf8(byte[] input) {
    return looksLikeUtf8(input, 0, input.length);
}

/**
 * Tests if a byte array appears to be a valid UTF-8 encoded string, starting from the specified offset and ending at
 * the specified limit.
 * <p>
 * UTF-8 is a variable-length encoding that can encode all Unicode characters in a single byte, two bytes, three bytes,
 * or four bytes. This method checks for the presence of the UTF-8 BOM (byte order mark) and verifies that the encoded
 * bytes match the UTF-8 encoding rules. If the bytes appear to be a valid UTF-8 encoded string, this method returns
 * true; otherwise, it returns false.
 * <p>
 * Note that this method does not attempt to decode the bytes as a UTF-8 encoded string. It only checks whether the
 * bytes appear to be a valid UTF-8 encoded string.
 * @param input the byte array to check
 * @param offset the starting offset
 * @param limit the ending limit
 * @return true if the byte array appears to be a valid UTF-8 encoded string; false otherwise
 */
public static boolean looksLikeUtf8(byte[] input, int offset, int limit) {
    int i = offset;
    // BOM:
    if (limit >= offset + 3
        && (input[i] & 0xFF) == 0xEF
        && (input[i + 1] & 0xFF) == 0xBB
        && (input[i + 2] & 0xFF) == 0xBF) {
        i += 3;
    }

    int end;
    boolean foundNonAscii = false;
    for (int j = limit; i < j; ++i) {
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

        if (end >= limit)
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