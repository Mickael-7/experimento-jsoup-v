private int nextIndexOf(CharSequence seq) {
    bufferUp();
    char startChar = seq.charAt(0);
    int offset = 0;
    for (int i = bufPos; i < bufLength; i++) {
        if (startChar != charBuf[i])
            while (++i < bufLength && startChar != charBuf[i]) {
                // empty
            }
        int j = i + 1;
        int last = j + seq.length() - 1;
        if (i < bufLength && last <= bufLength) {
            for (int k = 1; j < last && seq.charAt(k) == charBuf[j]; j++, k++) {
                // empty
            }
            if (j == last) // found full sequence
                return offset + i - bufPos;
        }
        offset = i + 1;
    }
    return -1;
}

private int nextIndexOf(CharSequence seq, int offset) {
    bufferUp();
    char startChar = seq.charAt(0);
    for (int i = offset; i < bufLength; i++) {
        if (startChar != charBuf[i])
            while (++i < bufLength && startChar != charBuf[i]) {
                // empty
            }
        int j = i + 1;
        int last = j + seq.length() - 1;
        if (i < bufLength && last <= bufLength) {
            for (int k = 1; j < last && seq.charAt(k) == charBuf[j]; j++, k++) {
                // empty
            }
            if (j == last) // found full sequence
                return offset + i - bufPos;
        }
    }
    return -1;
}

private int nextIndexOf(CharSequence seq, int offset, int limit) {
    bufferUp();
    char startChar = seq.charAt(0);
    for (int i = offset; i < Math.min(limit, bufLength); i++) {
        if (startChar != charBuf[i])
            while (++i < Math.min(limit, bufLength) && startChar != charBuf[i]) {
                // empty
            }
        int j = i + 1;
        int last = j + seq.length() - 1;
        if (i < Math.min(limit, bufLength) && last <= bufLength) {
            for (int k = 1; j < last && seq.charAt(k) == charBuf[j]; j++, k++) {
                // empty
            }
            if (j == last) // found full sequence
                return offset + i - bufPos;
        }
    }
    return -1;
}

private boolean hasMatch(char c, int offset) {
    bufferUp();
    for (int i = offset; i < bufLength; i++) {
        if (c == charBuf[i]) return true;
    }
    return false;
}

private boolean hasMatch(char c, int offset, int limit) {
    bufferUp();
    for (int i = offset; i < Math.min(limit, bufLength); i++) {
        if (c == charBuf[i]) return true;
    }
    return false;
}

private boolean hasMatch(CharSequence seq, int offset) {
    bufferUp();
    char startChar = seq.charAt(0);
    for (int i = offset; i < bufLength; i++) {
        if (startChar != charBuf[i])
            while (++i < bufLength && startChar != charBuf[i]) {
                // empty
            }
        int j = i + 1;
        int last = j + seq.length() - 1;
        if (i < bufLength && last <= bufLength) {
            for (int k = 1; j < last && seq.charAt(k) == charBuf[j]; j++, k++) {
                // empty
            }
            if (j == last) // found full sequence
                return true;
        }
    }
    return false;
}

private boolean hasMatch(CharSequence seq, int offset, int limit) {
    bufferUp();
    char startChar = seq.charAt(0);
    for (int i = offset; i < Math.min(limit, bufLength); i++) {
        if (startChar != charBuf[i])
            while (++i < Math.min(limit, bufLength) && startChar != charBuf[i]) {
                // empty
            }
        int j = i + 1;
        int last = j + seq.length() - 1;
        if (i < Math.min(limit, bufLength) && last <= bufLength) {
            for (int k = 1; j < last && seq.charAt(k) == charBuf[j]; j++, k++) {
                // empty
            }
            if (j == last) // found full sequence
                return true;
        }
    }
    return false;
}

private int findStart(char c, int offset) {
    bufferUp();
    for (int i = offset; i < bufLength; i++) {
        if (c == charBuf[i]) return i;
    }
    return -1;
}

private int findStart(char c, int offset, int limit) {
    bufferUp();
    for (int i = offset; i < Math.min(limit, bufLength); i++) {
        if (c == charBuf[i]) return i;
    }
    return -1;
}

private int findStart(CharSequence seq, int offset) {
    bufferUp();
    char startChar = seq.charAt(0);
    for (int i = offset; i < bufLength; i++) {
        if (startChar != charBuf[i])
            while (++i < bufLength && startChar != charBuf[i]) {
                // empty
            }
        int j = i + 1;
        int last = j + seq.length() - 1;
        if (i < bufLength && last <= bufLength) {
            for (int k = 1; j < last && seq.charAt(k) == charBuf[j]; j++, k++) {
                // empty
            }
            if (j == last) // found full sequence
                return i;
        }
    }
    return -1;
}

private int findStart(CharSequence seq, int offset, int limit) {
    bufferUp();
    char startChar = seq.charAt(0);
    for (int i = offset; i < Math.min(limit, bufLength); i++) {
        if (startChar != charBuf[i])
            while (++i < Math.min(limit, bufLength) && startChar != charBuf[i]) {
                // empty
            }
        int j = i + 1;
        int last = j + seq.length() - 1;
        if (i < Math.min(limit, bufLength) && last <= bufLength) {
            for (int k = 1; j < last && seq.charAt(k) == charBuf[j]; j++, k++) {
                // empty
            }
            if (j == last) // found full sequence
                return i;
        }
    }
    return -1;
}

private int nextIndexOf(CharSequence seq, int offset) {
    return nextIndexOf(seq, offset, bufLength);
}

private int nextIndexOf(CharSequence seq, int offset, int limit) {
    return nextIndexOf(seq, findStart(seq, offset, limit), limit);
}

private boolean hasMatch(char c, int offset, int limit) {
    return hasMatch(c, findStart(c, offset, limit), limit);
}

private boolean hasMatch(CharSequence seq, int offset, int limit) {
    return hasMatch(seq, findStart(seq, offset, limit), limit);
}

public int nextIndexOf(CharSequence seq) {
    return nextIndexOf(seq, 0);
}

public int nextIndexOf(CharSequence seq, int offset) {
    return nextIndexOf(seq, offset, bufLength);
}

public int nextIndexOf(CharSequence seq, int offset, int limit) {
    if (offset < 0 || offset > bufLength) {
        throw new IndexOutOfBoundsException("offset out of bounds");
    }
    if (limit < 0 || limit > bufLength) {
        throw new IndexOutOfBoundsException("limit out of bounds");
    }
    if (offset > limit) {
        throw new IndexOutOfBoundsException("offset > limit");
    }
    return nextIndexOf(seq, offset, limit);
}