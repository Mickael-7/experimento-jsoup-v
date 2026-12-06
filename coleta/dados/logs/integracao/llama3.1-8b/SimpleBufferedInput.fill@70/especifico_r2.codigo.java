private void fill() throws IOException {
    if (inReadFully) {
        return;
    }

    if (byteBuf == null) {
        byteBuf = BufferPool.borrow();
    }

    compact();
    bufLength = bufPos;

    if (lookahead >= 0) {
        fillWithLookahead();
    } else if (capped) {
        fillWithCap();
    } else {
        fillWithNoCap();
    }
}

private void fillWithLookahead() throws IOException {
    if (capRemaining <= 0) {
        return;
    }
    byteBuf[bufLength++] = (byte) lookahead;
    lookahead = -1;
    capRemaining--;
    fillWithCap();
}

private void fillWithCap() throws IOException {
    int toRead = Math.min(byteBuf.length - bufLength, capRemaining);
    if (toRead <= 0) {
        return;
    }

    int read = in.read(byteBuf, bufLength, toRead);
    if (read > 0) {
        bufLength += read;
        capRemaining -= read;
    }

    while (byteBuf.length - bufLength > 0 && (!capped || capRemaining > 0)) {
        try {
            if (in.available() < 1) {
                break;
            }
        } catch (IOException e) {
            break; // available() is advisory; keep the bytes we've already buffered
        }

        toRead = capped ? Math.min(byteBuf.length - bufLength, capRemaining) : byteBuf.length - bufLength;
        if (toRead <= 0) {
            break;
        }

        read = in.read(byteBuf, bufLength, toRead);
        if (read <= 0) {
            break;
        }

        bufLength += read;
        capRemaining -= read;
    }

    if (read == -1) {
        inReadFully = true;
    }
}

private void fillWithNoCap() throws IOException {
    int toRead = byteBuf.length - bufLength;
    if (toRead <= 0) {
        return;
    }

    int read = in.read(byteBuf, bufLength, toRead);
    if (read > 0) {
        bufLength += read;
    }

    if (read == -1) {
        inReadFully = true;
    }
}