@Override
public int read(byte[] b, int off, int len) throws IOException {
    if (readPos == 0) emitProgress(); // emits a progress

    if (interrupted) {
        return -1;
    }

    if (Thread.currentThread().isInterrupted()) {
        interrupted = true;
        return -1;
    }

    if (checkCappedAndRemaining(len)) {
        return -1;
    }

    if (checkTruncated()) {
        return -1;
    }

    return readWithTimeout(b, off, len);
}

private boolean checkCappedAndRemaining(int len) {
    return maxSize != 0 && remaining <= 0 && len > remaining;
}

private boolean checkTruncated() throws IOException {
    while (!truncated && maxSize != 0 && remaining <= 0) {
        if (expired()) {
            throw new SocketTimeoutException("Read timeout");
        }

        try {
            truncated = buff.hasMore();
            break;
        } catch (SocketTimeoutException e) {
            if (expired() || timeout == 0) {
                throw e;
            }
        }
    }
    return truncated;
}

private boolean expired() {
    if (timeout == 0) {
        return false;
    }

    final long now = System.nanoTime();
    final long dur = now - startTime;
    return (dur > timeout);
}

private int readWithTimeout(byte[] b, int off, int len) throws IOException {
    if (interrupted) {
        return -1;
    }

    if (Thread.currentThread().isInterrupted()) {
        interrupted = true;
        return -1;
    }

    if (checkCappedAndRemaining(len)) {
        return -1;
    }

    if (expired()) {
        throw new SocketTimeoutException("Read timeout");
    }

    try {
        final int read = super.read(b, off, len);
        if (read == -1) { // completed
            contentLength = readPos;
        } else {
            if (maxSize != 0 && read > 0) {
                remaining -= read; // track bytes returned to the caller
            }
            // todo: use long progress values in the public API; saturate until that is available
            readPos = read > Integer.MAX_VALUE - readPos ? Integer.MAX_VALUE : readPos + read;
        }
        emitProgress();
        return read;
    } catch (SocketTimeoutException e) {
        if (expired() || timeout == 0) {
            throw e;
        }
    }
}