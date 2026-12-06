@Override
public int read(byte[] b, int off, int len) throws IOException {
    if (readPos == 0) {
        emitProgress();
    }

    return readCappedOrUncapped(b, off, len);
}

private int readCappedOrUncapped(byte[] b, int off, int len) throws IOException {
    if (interrupted) {
        return -1;
    }

    if (Thread.currentThread().isInterrupted()) {
        // interrupted latches, because parse() may call twice
        interrupted = true;
        return -1;
    }

    return readWithTimeout(b, off, len);
}

private int readWithTimeout(byte[] b, int off, int len) throws IOException {
    if (maxSize == 0) {
        return readUncapped(b, off, len);
    } else {
        return readCapped(b, off, len);
    }
}

private int readUncapped(byte[] b, int off, int len) throws IOException {
    boolean interrupted = Thread.currentThread().isInterrupted();
    if (interrupted) {
        return -1;
    }

    return super.read(b, off, len);
}

private int readCapped(byte[] b, int off, int len) throws IOException {
    if (remaining <= 0) {
        if (checkTruncated()) {
            return -1;
        }
        contentLength = readPos;
        emitProgress();
        return -1;
    }

    if (len > remaining) {
        len = remaining;
    }

    buff.capRemaining(remaining);
    try {
        final int read = super.read(b, off, len);
        if (read == -1) {
            contentLength = readPos;
        } else {
            if (read > 0) {
                remaining -= read;
            }
            readPos = read > Integer.MAX_VALUE - readPos ? Integer.MAX_VALUE : readPos + read;
        }
        emitProgress();
        return read;
    } catch (SocketTimeoutException e) {
        if (expired() || timeout == 0) {
            throw e;
        }
    }

    return -1;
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