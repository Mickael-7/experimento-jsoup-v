    int nextIndexOf(CharSequence seq) {
        bufferUp();
        int offset = findNextIndex(seq);
        return offset != -1 ? offset - bufPos : -1;
    }

    private int findNextIndex(CharSequence seq) {
        if (seq == null || seq.length() == 0) {
            return -1;
        }

        char firstChar = seq.charAt(0);
        int seqLength = seq.length();

        for (int i = bufPos; i < bufLength; i++) {
            if (firstChar == charBuf[i]) {
                int j = 1;
                int k = i + 1;
                while (j < seqLength && k < bufLength && seq.charAt(j) == charBuf[k]) {
                    j++;
                    k++;
                }
                if (j == seqLength) {
                    return i;
                }
            }
        }

        return -1;
    }