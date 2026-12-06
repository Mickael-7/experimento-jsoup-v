    int nextIndexOf(CharSequence seq) {
        bufferUp();
        char startChar = seq.charAt(0);
        int offset = bufPos;
        int seqLength = seq.length();

        if (seqLength == 0) {
            return 0;
        }

        while (offset < bufLength) {
            if (startChar == charBuf[offset]) {
                int i = offset + 1;
                int last = i + seqLength - 1;

                if (last <= bufLength) {
                    boolean match = checkSequence(seq, i, last);
                    if (match) {
                        return offset - bufPos;
                    }
                }
            }
            offset++;
        }

        return -1;
    }

    private boolean checkSequence(CharSequence seq, int start, int end) {
        for (int i = 1; i < seq.length(); i++) {
            if (seq.charAt(i) != charBuf[start + i]) {
                return false;
            }
        }
        return true;
    }