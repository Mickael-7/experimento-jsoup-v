    int nextIndexOf(CharSequence seq) {
        bufferUp();
        int length = seq.length();
        if (length == 0) {
            return 0;
        }
        char firstChar = seq.charAt(0);
        int i = bufPos;
        int j = 0;
        while (i < bufLength) {
            if (charBuf[i] == firstChar) {
                int k = i + 1;
                int m = j + 1;
                while (m < length && k < bufLength && seq.charAt(m) == charBuf[k]) {
                    k++;
                    m++;
                }
                if (m == length) {
                    return i - bufPos;
                }
            }
            i++;
        }
        return -1;
    }