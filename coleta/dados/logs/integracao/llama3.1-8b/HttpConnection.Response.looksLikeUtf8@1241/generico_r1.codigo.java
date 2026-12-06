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

// moved to a separate method for better readability
private static void validateMimeContentType(String contentType) {
    Validate.notEmptyParam(contentType, "contentType");
    Validate.isFalse(contentType.indexOf('\r') != -1 || contentType.indexOf('\n') != -1,
        "The 'contentType' parameter must not contain CR or LF.");
}

/**
 * Validates that a multipart content-type cannot introduce another header line.
 */
private static void validateMimeContentType(String contentType) {
    Validate.notEmptyParam(contentType, "contentType");
    Validate.isFalse(contentType.indexOf('\r') != -1 || contentType.indexOf('\n') != -1,
        "The 'contentType' parameter must not contain CR or LF.");
}

private static boolean looksLikeUtf8(byte[] input) {
    return input.length >= 2 && (input[0] & 0xFF) == 0xEF && (input[1] & 0xFF) == 0xBB && (input[2] & 0xFF) == 0xBF
        || input.length >= 3 && (input[0] & 0xFF) == 0xFE && (input[1] & 0xFF) == 0xFF && (input[2] & 0xFF) == 0xBA;
}