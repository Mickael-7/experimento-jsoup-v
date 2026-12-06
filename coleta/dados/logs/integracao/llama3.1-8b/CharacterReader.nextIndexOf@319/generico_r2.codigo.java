/**
 * Returns the number of characters between the current position and the next instance of the input sequence
 *
 * @param seq scan target
 * @return offset between current position and next instance of target. -1 if not found.
 */
int nextIndexOf(CharSequence seq) {
    bufferUp();
    // doesn't handle scanning for surrogates
    char startChar = seq.charAt(0);
    int offset = findNextChar(startChar);
    if (offset == -1) {
        // check for sequence match
        int position = findNextSequence(seq);
        if (position == -1) return -1;
        return position - bufPos;
    } else {
        // check for sequence match
        int position = findSequenceInBuffer(seq, offset);
        if (position == -1) return -1;
        return position - bufPos;
    }
}

// find next char in buffer
private int findNextChar(char c) {
    for (int i = bufPos; i < bufLength; i++) {
        if (c == charBuf[i]) return i;
    }
    return -1;
}

// find sequence in buffer
private int findSequenceInBuffer(CharSequence seq, int offset) {
    int length = seq.length();
    for (int i = offset + 1; i < bufLength; i++) {
        int j = 0;
        while (j < length && i + j < bufLength && seq.charAt(j) == charBuf[i + j]) j++;
        if (j == length) return i;
    }
    return -1;
}

// find next sequence in buffer
private int findNextSequence(CharSequence seq) {
    int length = seq.length();
    int position = bufPos;
    for (int i = 0; i < bufLength - length + 1; i++) {
        int j = 0;
        boolean match = true;
        while (j < length && i + j < bufLength && seq.charAt(j) == charBuf[i + j]) j++;
        if (j == length) return i;
    }
    return -1;
}