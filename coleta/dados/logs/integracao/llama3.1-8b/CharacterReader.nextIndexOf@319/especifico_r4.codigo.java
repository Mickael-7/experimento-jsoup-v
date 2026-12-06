private boolean isNextIndexOfSequence(char[] charBuf, int bufPos, int bufLength, int startChar, CharSequence seq) {
    for (int offset = bufPos; offset < bufLength; offset++) {
        if (startChar != charBuf[offset])
            while (++offset < bufLength && startChar != charBuf[offset]) {
                /* empty */
            }
        int i = offset + 1;
        int last = i + seq.length() - 1;
        if (offset < bufLength && last <= bufLength) {
            for (int j = 1; i < last && seq.charAt(j) == charBuf[i]; i++, j++) {
                /* empty */
            }
            if (i == last) // found full sequence
                return true;
        }
    }
    return false;
}

private boolean isNextIndexOfSequenceIgnoreCase(char[] charBuf, int bufPos, int bufLength, int startChar, CharSequence seq) {
    for (int offset = bufPos; offset < bufLength; offset++) {
        if (startChar != charBuf[offset])
            while (++offset < bufLength && startChar != charBuf[offset]) {
                /* empty */
            }
        int i = offset + 1;
        int last = i + seq.length() - 1;
        if (offset < bufLength && last <= bufLength) {
            for (int j = 1; i < last && rangeMatchesIgnoreCase(seq, i); i++, j++) {
                /* empty */
            }
            if (i == last) // found full sequence
                return true;
        }
    }
    return false;
}

private boolean rangeMatchesIgnoreCase(CharSequence seq, int start) {
    for (int offset = 0; offset < seq.length(); offset++) {
        char scan = seq.charAt(offset);
        char target = charBuf[start + offset];
        if (scan == target) continue;

        scan = asciiLowerCase(scan);
        target = asciiLowerCase(target);
        if (scan != target) return false;
    }
    return true;
}

private int nextIndexOf(char c) {
    bufferUp();
    for (int i = bufPos; i < bufLength; i++) {
        if (c == charBuf[i])
            return i - bufPos;
    }
    return -1;
}

private int nextIndexOf(CharSequence seq) {
    bufferUp();
    char startChar = seq.charAt(0);
    for (int offset = bufPos; offset < bufLength; offset++) {
        if (startChar != charBuf[offset])
            while (++offset < bufLength && startChar != charBuf[offset]) {
                /* empty */
            }
        int i = offset + 1;
        int last = i + seq.length() - 1;
        if (offset < bufLength && last <= bufLength) {
            for (int j = 1; i < last && seq.charAt(j) == charBuf[i]; i++, j++) {
                /* empty */
            }
            if (i == last) // found full sequence
                return offset - bufPos;
        }
    }
    return -1;
}

private int nextIndexOfIgnoreCase(CharSequence seq) {
    bufferUp();
    char startChar = asciiLowerCase(seq.charAt(0));
    for (int offset = bufPos; offset < bufLength; offset++) {
        if (startChar != charBuf[offset])
            while (++offset < bufLength && startChar != charBuf[offset]) {
                /* empty */
            }
        int i = offset + 1;
        int last = i + seq.length() - 1;
        if (offset < bufLength && last <= bufLength) {
            for (int j = 1; i < last && rangeMatchesIgnoreCase(seq, i); i++, j++) {
                /* empty */
            }
            if (i == last) // found full sequence
                return offset - bufPos;
        }
    }
    return -1;
}