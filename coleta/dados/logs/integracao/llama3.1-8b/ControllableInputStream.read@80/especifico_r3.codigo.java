private int readSingleByte(byte[] b, int off, int len) {
    return read(b, off, 1);
}

private int readCappedOrUncapped(byte[] b, int off, int len) {
    boolean capped = maxSize != 0;
    if (interrupted)
        return -1;
    if (Thread.currentThread().isInterrupted()) {
        interrupted = true;
        return -1;
    }
    if (capped && remaining <= 0) {
        if (checkTruncated()) return -1;
        contentLength = readPos;
        emitProgress();
        return -1;
    }

    if (capped && len > remaining)
        len = remaining; // don't read more than desired, even if available
    if (capped) buff.capRemaining(remaining);
    else buff.uncap();

    return len;
}

private int readCappedThenUncap(byte[] b, int off, int len) {
    boolean capped = maxSize != 0;
    if (capped) {
        buff.capRemaining(remaining);
    } else {
        buff.uncap();
    }
    return len;
}

private int readCappedThenReapplyCap(byte[] b, int off, int len) {
    boolean capped = maxSize != 0;
    if (capped) {
        if (len > remaining) len = remaining;
        buff.capRemaining(remaining);
    } else {
        buff.uncap();
    }
    return len;
}

private int readWithTimeout(byte[] b, int off, int len) throws IOException {
    if (expired())
        throw new SocketTimeoutException("Read timeout");

    try {
        final int read = super.read(b, off, len);
        if (read == -1) { // completed
            contentLength = readPos;
        } else {
            if (capped && read > 0) {
                remaining -= read; // track bytes returned to the caller
            }
            // todo: use long progress values in the public API; saturate until that is available
            readPos = read > Integer.MAX_VALUE - readPos ? Integer.MAX_VALUE : readPos + read;
        }
        emitProgress();
        return read;
    } catch (SocketTimeoutException e) {
        if (expired() || timeout == 0)
            throw e;
    }
    return -1;
}

@Override
public int read(byte[] b, int off, int len) throws IOException {
    if (readPos == 0) emitProgress(); // emits a progress

    len = readCappedOrUncapped(b, off, len);

    if (len <= 0) return -1;

    int read = 0;
    while (true) { // loop trying to read until we get some data or hit the overall timeout, if we have one
        read = readWithTimeout(b, off, len);
        if (read == -1) break;

        if (capped && read > 0) {
            remaining -= read; // track bytes returned to the caller
        }
        // todo: use long progress values in the public API; saturate until that is available
        readPos = read > Integer.MAX_VALUE - readPos ? Integer.MAX_VALUE : readPos + read;

        if (capped) {
            buff.capRemaining(remaining);
        } else {
            buff.uncap();
        }

        if (read == len) break;
    }

    return read;
}

@Override
public int read() throws IOException {
    int read = readSingleByte(singleByte, 0, 1);
    return read == -1 ? -1 : singleByte[0] & 0xff;
}

@Override
public long skip(long requested) throws IOException {
    // implemented here so our cap accounting aligns
    if (requested <= 0) return 0;

    byte[] skipBuffer = SimpleBufferedInput.BufferPool.borrow();
    long skipped = 0;
    try {
        while (skipped < requested) {
            int read = read(skipBuffer, 0, (int) Math.min(requested - skipped, skipBuffer.length));
            if (read == -1) break;
            skipped += read;
        }
        return skipped;
    } finally {
        SimpleBufferedInput.BufferPool.release(skipBuffer);
    }
}

private boolean capped() {
    return maxSize != 0;
}

private boolean uncapped() {
    return maxSize == 0;
}

@Override
public void reset() throws IOException {
    if (markPos < 0) throw new IOException("Resetting to invalid mark");

    if (capped()) {
        buff.rewindToMark();
        buff.clearMark();
        truncated = false;
        remaining = maxSize - markPos;
        buff.capRemaining(remaining);
    } else {
        buff.reset();
        truncated = false;
        remaining = 0;
        buff.uncap();
    }

    readPos = markPos; // readPos is used for progress emits
    markPos = -1;
}

@Override
public void mark(int readlimit) {
    markPos = readPos;
    if (capped()) {
        buff.setMark();
    } else {
        buff.mark(readlimit);
    }
}

@Override
public void resetFullyRead() {
    if (capped()) {
        buff.resetFullyRead();
    } else {
        buff.reset();
    }
}

public void max(int newMax) {
    if (newMax == 0) {
        truncated = false;
        remaining = 0;
        buff.uncap();
    } else {
        remaining += newMax - maxSize;
        if (remaining < 0) remaining = 0;
        if (newMax == 0 || newMax > maxSize) truncated = false;
        maxSize = newMax;
        if (newMax != 0) buff.capRemaining(remaining);
    }
}

@Override
public boolean baseReadFully() {
    if (capped()) {
        return buff.baseReadFully();
    } else {
        return true;
    }
}

@Override
public boolean isTruncated() {
    return truncated;
}

private void checkTruncated() throws IOException {
    if (capped() && remaining <= 0) {
        if (expired()) throw new SocketTimeoutException("Read timeout");

        try {
            truncated = buff.hasMore();
        } catch (SocketTimeoutException e) {
            if (expired() || timeout == 0) throw e;
        }
    }
}