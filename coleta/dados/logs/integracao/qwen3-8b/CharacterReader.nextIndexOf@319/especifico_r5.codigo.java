    int nextIndexOf(CharSequence seq) {
        bufferUp();
        int offset = findNextIndex(seq);
        return offset != -1 ? offset - bufPos : -1;
    }

    private int findNextIndex(CharSequence seq) {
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
                // Not enough characters in the buffer to match the entire sequence
                continue;
            }

            for (int j = 1; i < last && seq.charAt(j) == charBuf[i]; i++, j++) {
                // Check if the rest of the sequence matches
            }

            if (i == last) {
                // Full sequence found
                return offset;
            }
        }

        return -1;
    }