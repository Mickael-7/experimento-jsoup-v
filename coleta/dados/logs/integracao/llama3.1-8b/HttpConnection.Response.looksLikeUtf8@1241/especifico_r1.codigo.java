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
 * Determines if a byte array looks like it contains valid UTF-8. This is done by attempting to read the array as UTF-8,
 * and then checking if the bytes contain any valid UTF-8 sequences. If the bytes are not valid UTF-8, this method returns
 * false. If the bytes are valid UTF-8, this method returns true.
 */
private static boolean looksLikeUtf8(byte[] input) {
    try {
        String temp = new String(input, 0, input.length, "UTF-8");
        return true;
    } catch (Exception e) {
        return false;
    }
}

/**
 * Determines if a byte array looks like it contains valid UTF-8. This is done by attempting to read the array as UTF-8,
 * and then checking if the bytes contain any valid UTF-8 sequences. If the bytes are not valid UTF-8, this method returns
 * false. If the bytes are valid UTF-8, this method returns true.
 */
private static boolean looksLikeUtf8(byte[] input) {
    try {
        String temp = new String(input, 0, input.length, "UTF-8");
        return looksLikeUtf8(temp.getBytes("UTF-8"));
    } catch (Exception e) {
        return false;
    }
}

/**
 * Determines if a byte array looks like it contains valid UTF-8. This is done by attempting to read the array as UTF-8,
 * and then checking if the bytes contain any valid UTF-8 sequences. If the bytes are not valid UTF-8, this method returns
 * false. If the bytes are valid UTF-8, this method returns true.
 */
private static boolean looksLikeUtf8(byte[] input) {
    try {
        String temp = new String(input, 0, input.length, "ISO-8859-1");
        return temp.equals(new String(input, 0, input.length, "UTF-8"));
    } catch (Exception e) {
        return false;
    }
}

/**
 * Determines if a byte array looks like it contains valid UTF-8. This is done by checking if the array starts with the
 * UTF-8 BOM, and then checking if the rest of the array contains any valid UTF-8 sequences. If the array does not start
 * with the UTF-8 BOM, or if the rest of the array does not contain any valid UTF-8 sequences, this method returns false.
 * If the array starts with the UTF-8 BOM and the rest of the array contains valid UTF-8 sequences, this method returns true.
 */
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
 * Determines if a byte array looks like it contains valid UTF-8. This is done by checking if the array starts with the
 * UTF-8 BOM, and then checking if the rest of the array contains any valid UTF-8 sequences. If the array does not start
 * with the UTF-8 BOM, or if the rest of the array does not contain any valid UTF-8 sequences, this method returns false.
 * If the array starts with the UTF-8 BOM and the rest of the array contains valid UTF-8 sequences, this method returns true.
 */
private static boolean looksLikeUtf8(byte[] input) {
    if (input.length < 3)
        return false;

    if (input[0] != 0xEF || input[1] != 0xBB || input[2] != 0xBF)
        return false;

    int i = 3;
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