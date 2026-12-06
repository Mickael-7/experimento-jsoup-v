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
        if (capped && capRemaining <= 0) {
            return;
        }

        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;

        if (capped) {
            capRemaining--;
        }
    }

    int toRead = capped ? Math.min(byteBuf.length - bufLength, capRemaining) : byteBuf.length - bufLength;
    if (toRead <= 0) {
        return;
    }

    int read = in.read(byteBuf, bufLength, toRead);
    if (read > 0) {
        bufLength += read;

        if (capped) {
            capRemaining -= read;
        }

        while (byteBuf.length - bufLength > 0 && (!capped || capRemaining > 0)) {
            try {
                if (in.available() < 1) {
                    break;
                }
            } catch (IOException e) {
                break;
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

            if (capped) {
                capRemaining -= read;
            }
        }
    }

    if (read == -1) {
        inReadFully = true;
    }
}

private void compactIfNotEmpty() {
    if (byteBuf == null || bufPos == 0) {
        return;
    }

    int keepFrom = bufMark >= 0 ? bufMark : bufPos;
    if (keepFrom <= 0) {
        return;
    }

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

private void refill() throws IOException {
    if (inReadFully) {
        return;
    }

    int toRead = capped ? Math.min(byteBuf.length - bufLength, capRemaining) : byteBuf.length - bufLength;
    if (toRead <= 0) {
        return;
    }

    int read = in.read(byteBuf, bufLength, toRead);
    if (read > 0) {
        bufLength += read;

        if (capped) {
            capRemaining -= read;
        }

        while (byteBuf.length - bufLength > 0 && (!capped || capRemaining > 0)) {
            try {
                if (in.available() < 1) {
                    break;
                }
            } catch (IOException e) {
                break;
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

            if (capped) {
                capRemaining -= read;
            }
        }
    }

    if (read == -1) {
        inReadFully = true;
    }
}

private void refillWithLookahead() throws IOException {
    if (inReadFully) {
        return;
    }

    if (capped && capRemaining <= 0) {
        return;
    }

    int toRead = capped ? Math.min(byteBuf.length - bufLength, capRemaining) : byteBuf.length - bufLength;
    if (toRead <= 0) {
        return;
    }

    byteBuf[bufLength++] = (byte) lookahead;
    lookahead = -1;

    if (capped) {
        capRemaining--;
    }

    refill();
}

private void fillWithBuffer() throws IOException {
    if (inReadFully) {
        return;
    }

    refill();
    compactIfNotEmpty();
    bufLength = bufPos;
}

private void fillWithLookahead() throws IOException {
    if (inReadFully) {
        return;
    }

    if (capped && capRemaining <= 0) {
        return;
    }

    byteBuf[bufLength++] = (byte) lookahead;
    lookahead = -1;

    if (capped) {
        capRemaining--;
    }

    fillWithBuffer();
}

private void fill() throws IOException {
    if (inReadFully) {
        return;
    }

    if (byteBuf == null) {
        byteBuf = BufferPool.borrow();
    }

    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) {
            return;
        }

        byteBuf[bufLength++] = (byte) lookahead;
        lookahead = -1;

        if (capped) {
            capRemaining--;
        }
    }

    if (bufLength == bufPos) {
        fillWithBuffer();
    } else if (lookahead >= 0) {
        fillWithLookahead();
    } else {
        refill();
    }
}