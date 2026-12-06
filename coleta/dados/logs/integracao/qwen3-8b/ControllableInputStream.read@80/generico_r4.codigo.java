    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        if (readPos == 0) emitProgress(); // emits a progress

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
            if (checkTruncated()) return -1;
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
    }