    int nextIndexOf(CharSequence seq) {
        bufferUp();
        return findNextIndex(seq);
    }

    private int findNextIndex(CharSequence seq) {
        if (seq == null || seq.length() == 0) {
            return -1;
        }

        char firstChar = seq.charAt(0);
        int seqLength = seq.length();

        for (int offset = bufPos; offset < bufLength; offset++) {
            if (firstChar == charBuf[offset]) {
                int endOffset = offset + seqLength;
                if (endOffset <= bufLength) {
                    if (checkSequence(seq, offset, seqLength)) {
                        return offset - bufPos;
                    }
                }
            }
        }

        return -1;
    }

    private boolean checkSequence(CharSequence seq, int start, int length) {
        for (int i = 1; i < length; i++) {
            if (seq.charAt(i) != charBuf[start + i]) {
                return false;
            }
        }
        return true;
    }