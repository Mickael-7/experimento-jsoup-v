private void fill() throws IOException {
    Validate.notNull(byteBuf); // Move this assert here to prevent null pointer exception
    if (inReadFully) return;

    compact();
    bufLength = bufPos;

    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) return;
        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;
        if (capped) capRemaining--;
    }

    int toRead = capped ? Math.min(byteBuf.length - bufLength, capRemaining) : byteBuf.length - bufLength;
    if (toRead <= 0) return;
    int read = in.read(byteBuf, bufLength, toRead);
    if (read > 0) {
        bufLength += read;
        if (capped) capRemaining -= read;
        while (byteBuf.length - bufLength > 0 && (!capped || capRemaining > 0)) {
            try {
                if (in.available() < 1) break;
            } catch (IOException e) {
                break;
            }
            toRead = capped ? Math.min(byteBuf.length - bufLength, capRemaining) : byteBuf.length - bufLength;
            if (toRead <= 0) break;
            read = in.read(byteBuf, bufLength, toRead);
            if (read <= 0) break;
            bufLength += read;
            if (capped) capRemaining -= read;
        }
    }
    if (read == -1) inReadFully = true;
}

private void compact() {
    if (byteBuf == null || bufPos == 0) return;

    int keepFrom = bufMark >= 0 ? bufMark : bufPos;
    if (keepFrom <= 0) return;

    int remaining = bufLength - keepFrom;
    if (remaining > 0) {
        System.arraycopy(byteBuf, keepFrom, byteBuf, 0, remaining);
    }
    bufLength = remaining;
    bufPos -= keepFrom;
    if (bufMark >= 0) {
        bufMark -= keepFrom;
    }
}

private byte[] getBuf() {
    Validate.notNull(byteBuf);
    return byteBuf;
}

public void fillWithInitialCapacity(int capacity) throws IOException {
    Validate.notNull(byteBuf);
    if (inReadFully) return;

    compact();
    bufLength = bufPos;

    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) return;
        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;
        if (capped) capRemaining--;
    }

    int toRead = capped ? Math.min(capacity, capRemaining) : capacity;
    if (toRead <= 0) return;
    int read = in.read(byteBuf, bufLength, toRead);
    if (read > 0) {
        bufLength += read;
        if (capped) capRemaining -= read;
        while (byteBuf.length - bufLength > 0 && (!capped || capRemaining > 0)) {
            try {
                if (in.available() < 1) break;
            } catch (IOException e) {
                break;
            }
            toRead = capped ? Math.min(byteBuf.length - bufLength, capRemaining) : byteBuf.length - bufLength;
            if (toRead <= 0) break;
            read = in.read(byteBuf, bufLength, toRead);
            if (read <= 0) break;
            bufLength += read;
            if (capped) capRemaining -= read;
        }
    }
    if (read == -1) inReadFully = true;
}