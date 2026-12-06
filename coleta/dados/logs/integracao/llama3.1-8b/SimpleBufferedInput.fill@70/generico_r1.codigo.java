private void fill() throws IOException {
    if (inReadFully) return;
    if (byteBuf == null) { // get one on first demand
        byteBuf = BufferPool.borrow();
    }

    compact();
    bufLength = bufPos;
    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) return;
        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;
        if (capped) capRemaining--;
    }

    fillBuffer();
}

private void fillBuffer() throws IOException {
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