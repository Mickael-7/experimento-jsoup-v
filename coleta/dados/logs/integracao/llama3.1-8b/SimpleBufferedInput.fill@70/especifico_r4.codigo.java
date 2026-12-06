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

private void fillWithCap(int newRemaining) throws IOException {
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

    capRemaining(newRemaining);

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

private void fillWithoutCap() throws IOException {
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
    }

    int toRead = byteBuf.length - bufLength;

    if (toRead <= 0) {
        return;
    }

    int read = in.read(byteBuf, bufLength, toRead);

    if (read > 0) {
        bufLength += read;

        while (byteBuf.length - bufLength > 0) {
            try {
                if (in.available() < 1) {
                    break;
                }
            } catch (IOException e) {
                break;
            }

            toRead = byteBuf.length - bufLength;

            if (toRead <= 0) {
                break;
            }

            read = in.read(byteBuf, bufLength, toRead);

            if (read <= 0) {
                break;
            }

            bufLength += read;
        }
    }

    if (read == -1) {
        inReadFully = true;
    }
}

@Override
public int read() throws IOException {
    if (bufPos >= bufLength) {
        fill();
        if (bufPos >= bufLength) {
            return -1;
        }
    }
    return getBuf()[bufPos++] & 0xff;
}

@Override
public int read(byte[] dest, int offset, int desiredLen) throws IOException {
    Validate.notNull(dest);
    if (offset < 0 || desiredLen < 0 || desiredLen > dest.length - offset) {
        throw new IndexOutOfBoundsException();
    } else if (desiredLen == 0) {
        return 0;
    }

    int bufAvail = bufLength - bufPos;
    if (bufAvail <= 0) { // can't serve from the buffer
        if (capped) {
            fillWithCap(capRemaining);
        } else {
            fillWithoutCap();
        }
        bufAvail = bufLength - bufPos;
    }

    int read = Math.min(bufAvail, desiredLen);
    if (read <= 0) {
        return -1;
    }

    System.arraycopy(getBuf(), bufPos, dest, offset, read);
    bufPos += read;
    return read;
}