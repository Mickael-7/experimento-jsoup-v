private void fillIfRequired() throws IOException {
    if (inReadFully) return;
    if (byteBuf == null) { // get one on first demand
        byteBuf = BufferPool.borrow();
    }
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

private void fill() throws IOException {
    fillIfRequired();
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
        while (byteBuf.length - bufLength > 0 && (!capped || capRemaining > 0)) { // read in more if we have space, without blocking
            try {
                if (in.available() < 1) break;
            } catch (IOException e) {
                break; // available() is advisory; keep the bytes we've already buffered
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

private void fillLoop() throws IOException {
    if (inReadFully) return;
    if (byteBuf == null) { // get one on first demand
        byteBuf = BufferPool.borrow();
    }
    compact();
    bufLength = bufPos;
    int toRead;
    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) return;
        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;
        if (capped) capRemaining--;
    }
    if (capped) {
        toRead = Math.min(byteBuf.length - bufLength, capRemaining);
    } else {
        toRead = byteBuf.length - bufLength;
    }
    if (toRead <= 0) return;
    int read = in.read(byteBuf, bufLength, toRead);
    if (read > 0) {
        bufLength += read;
        if (capped) capRemaining -= read;
        while (byteBuf.length - bufLength > 0 && (!capped || capRemaining > 0)) { // read in more if we have space, without blocking
            try {
                if (in.available() < 1) break;
            } catch (IOException e) {
                break; // available() is advisory; keep the bytes we've already buffered
            }
            if (capped) {
                toRead = Math.min(byteBuf.length - bufLength, capRemaining);
            } else {
                toRead = byteBuf.length - bufLength;
            }
            if (toRead <= 0) break;
            read = in.read(byteBuf, bufLength, toRead);
            if (read <= 0) break;
            bufLength += read;
            if (capped) capRemaining -= read;
        }
    }
    if (read == -1) inReadFully = true;
}

private void refill() throws IOException {
    if (inReadFully) return;
    if (byteBuf == null) { // get one on first demand
        byteBuf = BufferPool.borrow();
    }
    compact();
    bufLength = bufPos;
    int toRead;
    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) return;
        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;
        if (capped) capRemaining--;
    }
    if (capped) {
        toRead = Math.min(byteBuf.length - bufLength, capRemaining);
    } else {
        toRead = byteBuf.length - bufLength;
    }
    if (toRead <= 0) return;
    int read = in.read(byteBuf, bufLength, toRead);
    if (read > 0) {
        bufLength += read;
        if (capped) capRemaining -= read;
    }
    if (read == -1) inReadFully = true;
}

private void fillLoop2() throws IOException {
    if (inReadFully) return;
    if (byteBuf == null) { // get one on first demand
        byteBuf = BufferPool.borrow();
    }
    compact();
    bufLength = bufPos;
    int toRead;
    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) return;
        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;
        if (capped) capRemaining--;
    }
    if (capped) {
        toRead = Math.min(byteBuf.length - bufLength, capRemaining);
    } else {
        toRead = byteBuf.length - bufLength;
    }
    if (toRead > 0) {
        int read = in.read(byteBuf, bufLength, toRead);
        if (read > 0) {
            bufLength += read;
            if (capped) capRemaining -= read;
        }
    }
    if (in.available() > 0) {
        refill();
    }
    if (inReadFully) {
        inReadFully = true;
    }
}

private void fillLoop3() throws IOException {
    if (inReadFully) return;
    if (byteBuf == null) { // get one on first demand
        byteBuf = BufferPool.borrow();
    }
    compact();
    bufLength = bufPos;
    int toRead;
    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) return;
        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;
        if (capped) capRemaining--;
    }
    if (capped) {
        toRead = Math.min(byteBuf.length - bufLength, capRemaining);
    } else {
        toRead = byteBuf.length - bufLength;
    }
    if (toRead > 0) {
        int read = in.read(byteBuf, bufLength, toRead);
        if (read > 0) {
            bufLength += read;
            if (capped) capRemaining -= read;
        }
        while (byteBuf.length - bufLength > 0 && (!capped || capRemaining > 0)) {
            if (in.available() < 1) break;
            if (capped) {
                toRead = Math.min(byteBuf.length - bufLength, capRemaining);
            } else {
                toRead = byteBuf.length - bufLength;
            }
            if (toRead <= 0) break;
            read = in.read(byteBuf, bufLength, toRead);
            if (read <= 0) break;
            bufLength += read;
            if (capped) capRemaining -= read;
        }
    }
    if (read == -1) inReadFully = true;
}

private void fillLoop4() throws IOException {
    if (inReadFully) return;
    if (byteBuf == null) { // get one on first demand
        byteBuf = BufferPool.borrow();
    }
    compact();
    bufLength = bufPos;
    int toRead;
    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) return;
        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;
        if (capped) capRemaining--;
    }
    if (capped) {
        toRead = Math.min(byteBuf.length - bufLength, capRemaining);
    } else {
        toRead = byteBuf.length - bufLength;
    }
    if (toRead > 0) {
        int read = in.read(byteBuf, bufLength, toRead);
        if (read > 0) {
            bufLength += read;
            if (capped) capRemaining -= read;
        }
        if (in.available() > 0) {
            refill();
        }
    }
    if (inReadFully) {
        inReadFully = true;
    }
}

@Override
public int read() throws IOException {
    if (bufPos >= bufLength) {
        fillLoop2();
        if (bufPos >= bufLength)
            return -1;
    }
    return getBuf()[bufPos++] & 0xff;
}

@Override
public int read(byte[] dest, int offset, int desiredLen) throws IOException {
    Validate.notNull(dest);
    if (offset < 0 || desiredLen < 0 || desiredLen >