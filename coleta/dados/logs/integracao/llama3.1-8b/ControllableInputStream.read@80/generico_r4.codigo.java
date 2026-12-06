@Override
public int read(byte[] b, int off, int len) throws IOException {
    if (readPos == 0) {
        emitProgress(); // emits a progress
    }

    boolean capped = maxSize != 0;
    if (interrupted) {
        return -1;
    }
    if (Thread.currentThread().isInterrupted()) {
        // interrupted latches, because parse() may call twice
        interrupted = true;
        return -1;
    }
    if (capped && remaining <= 0) {
        if (checkTruncated()) {
            return -1;
        }
        contentLength = readPos;
        emitProgress();
        return -1;
    }

    if (capped && len > remaining) {
        len = remaining; // don't read more than desired, even if available
    }
    if (capped) {
        buff.capRemaining(remaining);
    } else {
        buff.uncap();
    }

    int bytesRead = 0;
    while (true) { // loop trying to read until we get some data or hit the overall timeout, if we have one
        if (expired()) {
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
            emitProgress();
            bytesRead = read;
            break;
        } catch (SocketTimeoutException e) {
            if (expired() || timeout == 0) {
                throw e;
            }
        }
    }

    if (bytesRead == -1) {
        return -1;
    } else if (capped && remaining > 0) {
        // Read remaining bytes if the maximum size has not been reached
        return readRemainingBytes(b, off, len);
    } else {
        return bytesRead;
    }
}

private int readRemainingBytes(byte[] b, int off, int len) throws IOException {
    int bytesRead = 0;
    while (true) { // loop trying to read until we get some data or hit the overall timeout, if we have one
        if (expired()) {
            throw new SocketTimeoutException("Read timeout");
        }

        try {
            final int read = super.read(b, off, len);
            if (read == -1) { // completed
                contentLength = readPos;
                break;
            } else {
                if (capped && read > 0) {
                    remaining -= read; // track bytes returned to the caller
                }
                // todo: use long progress values in the public API; saturate until that is available
                readPos = read > Integer.MAX_VALUE - readPos ? Integer.MAX_VALUE : readPos + read;
                bytesRead += read;
            }
            emitProgress();
        } catch (SocketTimeoutException e) {
            if (expired() || timeout == 0) {
                throw e;
            }
        }
    }

    return bytesRead;
}

/**
 * Reads the remaining bytes in the input stream.
 *
 * @param b the byte array to read into
 * @param off the starting index of the byte array
 * @param len the maximum number of bytes to read
 * @return the number of bytes read
 * @throws IOException if an I/O error occurs
 */
private int readRemainingBytes(byte[] b, int off, int len) throws IOException;