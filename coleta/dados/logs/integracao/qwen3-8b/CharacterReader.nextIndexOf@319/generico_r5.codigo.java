    int nextIndexOf(CharSequence seq) {
        bufferUp();
        int length = seq.length();
        if (length == 0) {
            return 0;
        }
        char firstChar = seq.charAt(0);
        int start = bufPos;
        int end = bufLength;
        for (int i = start; i < end; i++) {
            if (charBuf[i] == firstChar) {
                int j = 1;
                int k = i + 1;
                while (j < length && k < end && seq.charAt(j) == charBuf[k]) {
                    j++;
                    k++;
                }
                if (j == length) {
                    return i - start;
                }
            }
        }
        return -1;
    }