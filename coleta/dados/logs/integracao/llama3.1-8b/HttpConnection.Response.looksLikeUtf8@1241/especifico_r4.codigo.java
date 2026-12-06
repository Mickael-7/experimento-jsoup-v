/**
 * Determines if a byte array looks like UTF-8.
 * <p>See <a href="https://www.ietf.org/rfc/rfc3629.txt">RFC 3629</a> for more information.</p>
 * @param input the byte array to test
 * @return true if the byte array looks like UTF-8, false otherwise
 */
private static boolean looksLikeUtf8(byte[] input) {
    // BOM:
    if (input.length >= 3
        && (input[0] & 0xFF) == 0xEF
        && (input[1] & 0xFF) == 0xBB
        && (input[2] & 0xFF) == 0xBF) {
        return true;
    }

    int i = 0;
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
 * Determines if a byte array looks like UTF-8.
 * <p>See <a href="https://www.ietf.org/rfc/rfc3629.txt">RFC 3629</a> for more information.</p>
 * @param input the byte array to test
 * @return true if the byte array looks like UTF-8, false otherwise
 */
public static boolean looksLikeUtf8(byte[] input) {
    return looksLikeUtf8(input);
}

/**
 * Determines if a byte array starts with a UTF-8 BOM.
 * @param input the byte array to test
 * @return true if the byte array starts with a UTF-8 BOM, false otherwise
 */
private static boolean isUtf8Bom(byte[] input) {
    return input.length >= 3
        && (input[0] & 0xFF) == 0xEF
        && (input[1] & 0xFF) == 0xBB
        && (input[2] & 0xFF) == 0xBF;
}

/**
 * Determines if a byte array contains any non-ASCII characters.
 * @param input the byte array to test
 * @return true if the byte array contains any non-ASCII characters, false otherwise
 */
private static boolean containsNonAscii(byte[] input) {
    for (byte b : input) {
        if ((b & 0x80) != 0) {
            return true;
        }
    }
    return false;
}

/**
 * Determines if a byte array looks like UTF-8.
 * <p>See <a href="https://www.ietf.org/rfc/rfc3629.txt">RFC 3629</a> for more information.</p>
 * @param input the byte array to test
 * @return true if the byte array looks like UTF-8, false otherwise
 */
private static boolean looksLikeUtf8(byte[] input) {
    if (isUtf8Bom(input)) {
        return true;
    }

    int i = 0;
    int end;
    boolean foundNonAscii = containsNonAscii(input);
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
 * Determines if a byte array looks like UTF-8.
 * <p>See <a href="https://www.ietf.org/rfc/rfc3629.txt">RFC 3629</a> for more information.</p>
 * @param input the byte array to test
 * @return true if the byte array looks like UTF-8, false otherwise
 */
public static boolean looksLikeUtf8(byte[] input) {
    return looksLikeUtf8(input);
}