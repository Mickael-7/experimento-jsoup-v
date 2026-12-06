private int nextIndexOf(CharSequence seq) {
    bufferUp();
    char startChar = seq.charAt(0);
    int offset = findStart(seq, startChar);
    if (offset != -1) {
        int i = offset + 1;
        int last = i + seq.length()-1;
        if (last <= bufLength) {
            for (int j = 1; i < last && seq.charAt(j) == charBuf[i]; i++, j++) { /* empty */ }
            if (i == last) // found full sequence
                return offset - bufPos;
        }
    }
    return -1;
}

private int findStart(CharSequence seq, char startChar) {
    int pos = bufPos;
    int remaining = bufLength;
    while (pos < remaining) {
        if (charBuf[pos] == startChar) return pos;
        pos++;
    }
    return -1;
}