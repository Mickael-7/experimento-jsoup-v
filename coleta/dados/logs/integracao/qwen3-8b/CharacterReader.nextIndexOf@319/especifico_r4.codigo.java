    int nextIndexOf(CharSequence seq) {
        bufferUp();
        return findNextIndex(seq);
    }

    private int findNextIndex(CharSequence seq) {
        if (seq == null || seq.length() == 0) {
            return -1;
        }

        char startChar = seq.charAt(0);
        int seqLength = seq.length();

        for (int offset = bufPos; offset < bufLength; offset++) {
            if (startChar != charBuf[offset]) {
                while (++offset < bufLength && startChar != charBuf[offset]) {
                    // Skip characters that do not match the start character
                }
            }

            if (offset >= bufLength) {
                return -1;
            }

            int i = offset + 1;
            int last = i + seqLength - 1;

            if (last > bufLength) {
                // Not enough characters in the current buffer to match the entire sequence
                if (isBufferFull()) {
                    return -1;
                }
                continue;
            }

            boolean matchFound = true;
            for (int j = 1; i < last && j < seqLength; i++, j++) {
                if (charBuf[i] != seq.charAt(j)) {
                    matchFound = false;
                    break;
                }
            }

            if (matchFound) {
                return offset - bufPos;
            }
        }

        return -1;
    }

    private boolean isBufferFull() {
        return bufPos >= bufLength;
    }