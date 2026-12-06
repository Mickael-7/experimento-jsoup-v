private int nextIndexOf(CharSequence seq) {
    bufferUp();
    char startChar = seq.charAt(0);
    int index = nextIndexOf(startChar);
    if (index == -1) return -1;

    int offset = index + 1;
    int last = offset + seq.length() - 1;
    if (offset < bufLength && last <= bufLength) {
        for (int j = 1; i < last && seq.charAt(j) == charBuf[i]; i++, j++) { /* empty */ }
        if (i == last) // found full sequence
            return offset - bufPos;
    }
    return -1;
}

private int nextIndexOf(char c) {
    bufferUp();
    for (int i = bufPos; i < bufLength; i++) {
        if (c == charBuf[i])
            return i - bufPos;
    }
    return -1;
}