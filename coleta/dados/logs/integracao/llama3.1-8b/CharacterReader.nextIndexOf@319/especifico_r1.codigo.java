private int nextIndexOf(CharSequence seq) {
    bufferUp();
    int startCharIndex = nextIndexOf(seq.charAt(0));
    if (startCharIndex == -1) return -1;

    int offset = startCharIndex + 1;
    int sequenceLength = seq.length();
    int endCharIndex = offset;
    for (int i = 1; i < sequenceLength; i++) {
        endCharIndex = nextIndexOf(seq.charAt(i), endCharIndex + 1);
        if (endCharIndex == -1) return -1;
    }

    return endCharIndex - offset;
}

private int nextIndexOf(char c, int start) {
    for (int i = start; i < bufLength; i++) {
        if (c == charBuf[i])
            return i;
    }
    return -1;
}