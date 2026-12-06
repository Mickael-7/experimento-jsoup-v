@Override
public int read(byte[] b, int off, int len) throws IOException {
    if (readPos == 0) {
        emitProgress();
    }

    if (interrupted) {
        return -1;
    }

    if (Thread.currentThread().isInterrupted()) {
        interrupted = true;
        return -1;
    }

    if (maxSize != 0 && remaining <= 0) {
        if (checkTruncated()) {
            return -1;
        }
        contentLength = readPos;
        emitProgress();
        return -1;
    }

    if (maxSize != 0 && len > remaining) {
        len = remaining;
    }

    if (maxSize != 0) {
        buff.capRemaining(remaining);
    } else {
        buff.uncap();
    }

    while (true) {
        if (expired()) {
            throw new SocketTimeoutException("Read timeout");
        }

        try {
            final int read = super.read(b, off, len);
            if (read == -1) {
                contentLength = readPos;
            } else {
                if (maxSize != 0 && read > 0) {
                    remaining -= read;
                }
                readPos = Math.min(Integer.MAX_VALUE, readPos + read);
            }
            emitProgress();
            return read;
        } catch (SocketTimeoutException e) {
            if (expired() || timeout == 0) {
                throw e;
            }
        }
    }
}