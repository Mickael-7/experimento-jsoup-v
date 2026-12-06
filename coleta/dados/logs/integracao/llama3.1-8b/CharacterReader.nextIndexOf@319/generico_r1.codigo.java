int nextIndexOf(CharSequence seq) {
    bufferUp();
    if (seq.length() == 0)
        throw new IllegalArgumentException("Sequence cannot be empty");
    
    char startChar = seq.charAt(0);
    int offset = bufPos;
    for (; offset < bufLength; offset++) {
        if (startChar == charBuf[offset])
            break;
    }
    
    int i = offset + 1;
    int last = i + seq.length() - 1;
    if (offset < bufLength && last <= bufLength) {
        for (int j = 1; i < last && seq.charAt(j) == charBuf[i]; i++, j++) { /* empty */ }
        if (i == last) // found full sequence
            return offset - bufPos;
    }
    return -1;
}