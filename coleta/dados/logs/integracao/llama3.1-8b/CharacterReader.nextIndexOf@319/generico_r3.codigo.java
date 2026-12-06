private int nextIndexOf(CharSequence seq) {
    bufferUp();
    int startChar = asciiLowerCase(seq.charAt(0));
    for (int offset = bufPos; offset < bufLength; offset++) {
        if (asciiLowerCase(charBuf[offset]) == startChar) {
            int i = offset + 1;
            int last = i + seq.length()-1;
            if (offset < bufLength && last <= bufLength) {
                for (int j = 1; i < last && asciiLowerCase(seq.charAt(j)) == asciiLowerCase(charBuf[i]); i++, j++) { /* empty */ }
                if (i == last) // found full sequence
                    return offset - bufPos;
            }
        }
    }
    return -1;
}