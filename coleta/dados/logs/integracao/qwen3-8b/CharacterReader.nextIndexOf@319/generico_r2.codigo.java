int nextIndexOf(CharSequence seq) {
    bufferUp();
    int seqLength = seq.length();
    if (seqLength == 0) {
        return 0;
    }

    int start = bufPos;
    int end = bufLength;
    int i = start;

    while (i < end) {
        if (matchesSequence(seq, seqLength, i)) {
            return i - start;
        }
        i++;
    }

    return -1;
}

private boolean matchesSequence(CharSequence seq, int seqLength, int start) {
    for (int j = 0; j < seqLength; j++) {
        if (start + j >= bufLength || seq.charAt(j) != charBuf[start + j]) {
            return false;
        }
    }
    return true;
}