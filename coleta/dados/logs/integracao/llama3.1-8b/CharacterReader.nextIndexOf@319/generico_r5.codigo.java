private int nextIndexOf(CharSequence seq) {
    bufferUp();
    if (seq.length() == 0) {
        return -1; // empty sequence
    }

    char startChar = seq.charAt(0);
    int offset = bufPos;
    while (offset < bufLength) {
        if (startChar != charBuf[offset]) {
            while (++offset < bufLength && startChar != charBuf[offset]) { /* empty */ }
        }
        int i = offset + 1;
        int last = i + seq.length() - 1;
        if (offset < bufLength && last <= bufLength) {
            for (int j = 1; i < last && seq.charAt(j) == charBuf[i]; i++, j++) { /* empty */ }
            if (i == last) { // found full sequence
                return offset - bufPos;
            }
        }
    }
    return -1;
}

private int nextIndexOf(char c) {
    return nextIndexOf(String.valueOf(c));
}

private int nextIndexOf(String seq) {
    return nextIndexOf(new StringReader(seq));
}

private static String getChars(CharSequence seq) {
    return seq.toString();
}

private static boolean matches(String seq, int start, int count, String cached) {
    if (count > seq.length()) return false;
    return rangeEquals(getChars(seq), start, count, cached);
}

private static boolean rangeEquals(char[] charBuf, int start, int count, String cached) {
    if (count == cached.length()) {
        int i = start;
        int j = 0;
        while (count-- != 0) {
            if (charBuf[i++] != cached.charAt(j++))
                return false;
        }
        return true;
    }
    return false;
}

private static boolean matches(String seq, int start, int count, String cached) {
    return rangeEquals(getChars(seq), start, count, cached);
}