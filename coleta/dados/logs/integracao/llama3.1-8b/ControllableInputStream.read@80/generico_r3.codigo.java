@Override
public int read(byte[] b, int off, int len) throws IOException {
    if (readPos == 0) emitProgress(); // emits a progress

    if (isInterrupted()) {
        return -1;
    }

    if (isTruncated()) {
        return -1;
    }

    if (hasCap() && len > getRemaining()) {
        len = getRemaining(); // don't read more than desired, even if available
    }

    if (hasCap()) {
        getBuffer().capRemaining(len);
    } else {
        getBuffer().uncap();
    }

    while (true) { // loop trying to read until we get some data or hit the overall timeout, if we have one
        if (hasExpired()) {
            throw new SocketTimeoutException("Read timeout");
        }

        try {
            final int read = super.read(b, off, len);
            if (read == -1) { // completed
                contentLength = readPos;
            } else {
                if (hasCap() && read > 0) {
                    updateRemaining(-read); // track bytes returned to the caller
                }
                updateReadPos(read > Integer.MAX_VALUE - readPos ? Integer.MAX_VALUE : readPos + read);
            }
            emitProgress();
            return read;
        } catch (SocketTimeoutException e) {
            if (hasExpired() || getTimeout() == 0) {
                throw e;
            }
        }
    }
}

public boolean isInterrupted() {
    return interrupted;
}

public void setInterrupted(boolean interrupted) {
    this.interrupted = interrupted;
}

public boolean isTruncated() {
    return truncated;
}

public void setTruncated(boolean truncated) {
    this.truncated = truncated;
}

public int getRemaining() {
    return remaining;
}

public void updateRemaining(int remaining) {
    this.remaining = remaining;
}

public void setRemaining(int remaining) {
    this.remaining = remaining;
}

public boolean hasCap() {
    return maxSize != 0;
}

public int getMaxSize() {
    return maxSize;
}

public void setMaxSize(int maxSize) {
    this.maxSize = maxSize;
}

public long getTimeout() {
    return timeout;
}

public void setTimeout(long timeout) {
    this.timeout = timeout;
}

public long getStartTime() {
    return startTime;
}

public void setStartTime(long startTime) {
    this.startTime = startTime;
}

public boolean hasExpired() {
    return getTimeout() > 0 && System.nanoTime() - getStartTime() > getTimeout();
}

public BufferedInputStream getBuffer() {
    return buff;
}

private void emitProgress() {
    ProgressState<?> progress = this.progress;
    if (progress == null) return;
    // calculate percent complete if contentLength > 0 (and cap to 100.0 if totalRead > contentLength):
    float percent = contentLength > 0 ? Math.min(100f, getReadPos() * 100f / contentLength) : 0;
    progress.emit(getReadPos(), contentLength, percent);
    if (percent == 100.0f) this.progress = null; // detach once we reach 100%, so that any subsequent buffer hits don't report 100 again
}

public long getReadPos() {
    return readPos;
}

public void updateReadPos(long readPos) {
    this.readPos = readPos;
}