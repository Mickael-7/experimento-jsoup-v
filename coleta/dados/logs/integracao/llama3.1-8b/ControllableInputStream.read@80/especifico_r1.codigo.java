private int readSingleByte() throws IOException {
    return read(singleByte, 0, 1);
}

private int readBytes(byte[] b, int off, int len) throws IOException {
    if (readPos == 0) emitProgress(); // emits a progress

    boolean capped = maxSize != 0;
    if (interrupted)
        return -1;
    if (Thread.currentThread().isInterrupted()) {
        // interrupted latches, because parse() may call twice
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

    while (true) { // loop trying to read until we get some data or hit the overall timeout, if we have one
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
    }
}

@Override
public int read(byte[] b, int off, int len) throws IOException {
    if (len == 1) {
        return readSingleByte();
    } else {
        return readBytes(b, off, len);
    }
}

private void capRemaining() {
    if (maxSize != 0) {
        remaining = maxSize - readPos;
        buff.capRemaining(remaining);
    } else {
        remaining = 0;
        buff.uncap();
    }
}

@Override
public void reset() throws IOException {
    if (markPos < 0) throw new IOException("Resetting to invalid mark");
    buff.rewindToMark();
    buff.clearMark();
    truncated = false;
    capRemaining();
    readPos = markPos; // readPos is used for progress emits
    markPos = -1;
}

private void checkTruncated() throws IOException {
    while (!truncated && maxSize != 0 && remaining <= 0) {
        if (expired()) throw new SocketTimeoutException("Read timeout");
        try {
            truncated = buff.hasMore();
            break;
        } catch (SocketTimeoutException e) {
            if (expired() || timeout == 0) throw e;
        }
    }
}

@Override
public boolean checkTruncated() throws IOException {
    checkTruncated();
    return truncated;
}

private void capAndTruncate() {
    if (maxSize != 0 && remaining > 0) {
        remaining = 0;
        buff.uncap();
        truncated = true;
    }
}

@Override
public void max(int newMax) {
    remaining += newMax - maxSize; // update remaining to reflect the difference in the new maxsize
    if (remaining < 0) remaining = 0;
    if (newMax == 0 || newMax > maxSize) truncated = false;
    maxSize = newMax;
    capAndTruncate();
}