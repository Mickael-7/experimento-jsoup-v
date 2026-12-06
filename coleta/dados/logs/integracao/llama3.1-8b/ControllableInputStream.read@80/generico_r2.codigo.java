@Override
public int read(byte[] b, int off, int len) throws IOException {
    long startTimeNanos = System.nanoTime();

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

    int bytesRead = 0;
    while (true) { // loop trying to read until we get some data or hit the overall timeout, if we have one
        if (expired(startTimeNanos, timeout)) {
            throw new SocketTimeoutException("Read timeout");
        }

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
            bytesRead = read;
            emitProgress();
            return bytesRead;
        } catch (SocketTimeoutException e) {
            if (expired(startTimeNanos, timeout)) {
                throw e;
            }
        }
    }
}

private boolean expired(long startTimeNanos, long timeout) {
    if (timeout == 0)
        return false;

    final long now = System.nanoTime();
    final long dur = now - startTimeNanos;
    return (dur > timeout);
}