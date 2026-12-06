@Override
public int read(byte[] b, int off, int len) throws IOException {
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

    int bytesRead = 0;
    while (true) { // loop trying to read until we get some data or hit the overall timeout, if we have one
        if (expired())
            throw new SocketTimeoutException("Read timeout");

        try {
            final int read = super.read(b, off + bytesRead, len - bytesRead);
            if (read == -1) { // completed
                contentLength = readPos;
            } else {
                if (capped && read > 0) {
                    remaining -= read; // track bytes returned to the caller
                }
                // todo: use long progress values in the public API; saturate until that is available
                readPos = read > Integer.MAX_VALUE - readPos ? Integer.MAX_VALUE : readPos + read;
            }
            bytesRead += read;
            emitProgress();
            if (bytesRead == len) {
                return bytesRead;
            }
        } catch (SocketTimeoutException e) {
            if (expired() || timeout == 0)
                throw e;
        }
    }
}

private void emitProgress() {
    ProgressState<?> progress = this.progress;
    if (progress == null) return;
    // calculate percent complete if contentLength > 0 (and cap to 100.0 if totalRead > contentLength):
    float percent = contentLength > 0 ? Math.min(100f, readPos * 100f / contentLength) : 0;
    progress.emit(readPos, contentLength, percent);
    if (percent == 100.0f) this.progress = null; // detach once we reach 100%, so that any subsequent buffer hits don't report 100 again
}

private class ProgressState<ProgressContext> {
    private final Progress<ProgressContext> callback;
    private final ProgressContext context;

    ProgressState(Progress<ProgressContext> callback, ProgressContext context) {
        this.callback = callback;
        this.context = context;
    }

    void emit(int processed, int total, float percent) {
        callback.onProgress(processed, total, percent, context);
    }
}

// Added a new method to calculate the percentage of progress
public float getProgressPercentage() {
    if (contentLength > 0) {
        return Math.min(100f, readPos * 100f / contentLength);
    } else {
        return 0;
    }
}

// Added a new method to check if the stream has been truncated
public boolean hasStreamBeenTruncated() {
    return truncated;
}

// Renamed the method to better describe its purpose
private void checkForTruncatedStream() {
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

// Renamed the method to better describe its purpose
public boolean isStreamTruncated() {
    return truncated;
}