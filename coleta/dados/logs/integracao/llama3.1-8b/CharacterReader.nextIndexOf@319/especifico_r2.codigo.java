int nextIndexOf(CharSequence seq) {
    if (seq == null || seq.length() == 0) {
        return -1;
    }

    char startChar = seq.charAt(0);
    int offset = findStartChar(startChar);
    if (offset == -1) {
        return -1;
    }

    int remaining = bufLength - offset;
    if (remaining < seq.length()) {
        return -1;
    }

    return findNextInstance(seq, offset + 1);
}

private int findStartChar(char startChar) {
    for (int i = bufPos; i < bufLength; i++) {
        if (startChar == charBuf[i]) {
            return i;
        }
    }
    return -1;
}

private int findNextInstance(CharSequence seq, int offset) {
    int i = offset;
    int last = i + seq.length() - 1;
    if (last > bufLength) {
        return -1;
    }

    for (int j = 1; i < last && seq.charAt(j) == charBuf[i]; i++, j++) {
        /* empty */
    }
    return i == last ? i - bufPos : -1;
}