package org.jsoup.internal;

import org.jsoup.Progress;
import org.jsoup.helper.Validate;
import org.jspecify.annotations.Nullable;

import java.io.BufferedInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;

import static org.jsoup.internal.SharedConstants.DefaultBufferSize;

public class ControllableInputStream extends FilterInputStream {
    private final SimpleBufferedInput buff;
    private int maxSize;
    private long startTime;
    private long timeout = 0;
    private int remaining;
    private int markPos;
    private boolean interrupted;
    private boolean truncated;
    private boolean allowClose;
    private final byte[] singleByte = new byte[1];

    private @Nullable ProgressState<?> progress;
    private int contentLength;
    private int readPos;

    public ControllableInputStream(SimpleBufferedInput in, int maxSize) {
        super(in);
        Validate.isTrue(maxSize >= 0);
        buff = in;
        this.maxSize = maxSize;
        remaining = maxSize;
        markPos = -1;
        startTime = System.nanoTime();
        allowClose = true;
    }

    public static ControllableInputStream wrap(@Nullable InputStream in, int maxSize) {
        if (in instanceof ControllableInputStream)
            return (ControllableInputStream) in;
        else
            return new ControllableInputStream(new SimpleBufferedInput(in), maxSize);
    }

    public static ControllableInputStream wrap(InputStream in, int bufferSize, int maxSize) {
        return wrap(in, maxSize);
    }

    public int read() throws IOException {
        int read = read(singleByte, 0, 1);
        return read == -1 ? -1 : singleByte[0] & 0xff;
    }

    public int read(byte[] b, int off, int len) throws IOException {
        if (readPos == 0) emitProgress();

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

    public long skip(long requested) throws IOException {
        if (requested <= 0) {
            return 0;
        }

        byte[] skipBuffer = SimpleBufferedInput.BufferPool.borrow();
        long skipped = 0;
        try {
            while (skipped < requested) {
                int read = read(skipBuffer, 0, (int) Math.min(requested - skipped, skipBuffer.length));
                if (read == -1) {
                    break;
                }
                skipped += read;
            }
            return skipped;
        } finally {
            SimpleBufferedInput.BufferPool.release(skipBuffer);
        }
    }

    public boolean markSupported() {
        return true;
    }

    public static ByteBuffer readToByteBuffer(InputStream in, int max) throws IOException {
        Validate.isTrue(max >= 0, "maxSize must be 0 (unlimited) or larger");
        Validate.notNull(in);
        final boolean capped = max > 0;
        final byte[] readBuf = SimpleBufferedInput.BufferPool.borrow();
        final int outSize = capped ? Math.min(max, DefaultBufferSize) : DefaultBufferSize;
        ByteBuffer outBuf = ByteBuffer.allocate(outSize);

        try {
            int remaining = max;
            int read;
            while ((read = in.read(readBuf, 0, capped ? Math.min(remaining, DefaultBufferSize) : DefaultBufferSize)) != -1) {
                if (outBuf.remaining() < read) {
                    int newCapacity = (int) Math.max(outBuf.capacity() * 1.5, outBuf.capacity() + read);
                    ByteBuffer newBuffer = ByteBuffer.allocate(newCapacity);
                    outBuf.flip();
                    newBuffer.put(outBuf);
                    outBuf = newBuffer;
                }
                outBuf.put(readBuf, 0, read);
                if (capped) {
                    remaining -= read;
                    if (remaining <= 0) {
                        break;
                    }
                }
            }
            outBuf.flip();
            return outBuf;
        } finally {
            SimpleBufferedInput.BufferPool.release(readBuf);
        }
    }

    @SuppressWarnings("NonSynchronizedMethodOverridesSynchronizedMethod")
    public void reset() throws IOException {
        if (markPos < 0) {
            throw new IOException("Resetting to invalid mark");
        }
        buff.rewindToMark();
        buff.clearMark();
        truncated = false;
        if (maxSize != 0) {
            remaining = maxSize - markPos;
            buff.capRemaining(remaining);
        } else {
            remaining = 0;
            buff.uncap();
        }
        readPos = markPos;
        markPos = -1;
    }

    @SuppressWarnings("NonSynchronizedMethodOverridesSynchronizedMethod")
    public void mark(int readlimit) {
        markPos = readPos;
        buff.setMark();
    }

    public boolean baseReadFully() {
        return buff.baseReadFully();
    }

    public void resetFullyRead() {
        buff.resetFullyRead();
    }

    public int max() {
        return maxSize;
    }

    public void max(int newMax) {
        remaining += newMax - maxSize;
        if (remaining < 0) {
            remaining = 0;
        }
        if (newMax == 0 || newMax > maxSize) {
            truncated = false;
        }
        maxSize = newMax;
        if (newMax == 0) {
            buff.uncap();
        } else {
            buff.capRemaining(remaining);
        }
    }

    public boolean checkTruncated() throws IOException {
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

    public boolean isTruncated() {
        return truncated;
    }

    public void allowClose(boolean allowClose) {
        this.allowClose = allowClose;
    }

    @Override
    public void close() throws IOException {
        if (allowClose) {
            super.close();
        }
    }

    public ControllableInputStream timeout(long startTimeNanos, long timeoutMillis) {
        this.startTime = startTimeNanos;
        this.timeout = timeoutMillis * 1000000;
        return this;
    }

    private void emitProgress() {
        ProgressState<?> progress = this.progress;
        if (progress == null) {
            return;
        }
        float percent = contentLength > 0 ? Math.min(100f, readPos * 100f / contentLength) : 0;
        progress.emit(readPos, contentLength, percent);
        if (percent == 100.0f) {
            this.progress = null;
        }
    }

    public <ProgressContext> ControllableInputStream onProgress(int contentLength, Progress<ProgressContext> callback, ProgressContext context) {
        Validate.notNull(callback);
        Validate.notNull(context);
        this.contentLength = contentLength;
        this.progress = new ProgressState<>(callback, context);
        return this;
    }

    private boolean expired() {
        if (timeout == 0) {
            return false;
        }
        final long now = System.nanoTime();
        final long dur = now - startTime;
        return dur > timeout;
    }

    public BufferedInputStream inputStream() {
        return new BufferedInputStream(this);
    }

    private static class ProgressState<ProgressContext> {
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
}