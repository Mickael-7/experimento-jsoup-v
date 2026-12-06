package org.jsoup.internal;

import org.jsoup.helper.Validate;
import org.jspecify.annotations.Nullable;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.jsoup.internal.SharedConstants.DefaultBufferSize;

class SimpleBufferedInput extends FilterInputStream {
    static final int BufferSize = DefaultBufferSize;
    static final SoftPool<byte[]> BufferPool = new SoftPool<>(() -> new byte[BufferSize]);
    private boolean capped;
    private int capRemaining;
    private int lookahead = -1;

    private byte @Nullable [] byteBuf;
    private int bufPos;
    private int bufLength;
    private int bufMark = -1;
    private boolean inReadFully;

    SimpleBufferedInput(@Nullable InputStream in) {
        super(in);
        if (in == null) inReadFully = true;
    }

    @Override
    public int read() throws IOException {
        if (bufPos >= bufLength) {
            fill();
            if (bufPos >= bufLength)
                return -1;
        }
        return getBuf()[bufPos++] & 0xff;
    }

    @Override
    public int read(byte[] dest, int offset, int desiredLen) throws IOException {
        Validate.notNull(dest);
        if (offset < 0 || desiredLen < 0 || desiredLen > dest.length - offset) {
            throw new IndexOutOfBoundsException();
        } else if (desiredLen == 0) {
            return 0;
        }

        int bufAvail = bufLength - bufPos;
        if (bufAvail <= 0) {
            fill();
            bufAvail = bufLength - bufPos;
        }

        int read = Math.min(bufAvail, desiredLen);
        if (read <= 0) {
            return -1;
        }

        System.arraycopy(getBuf(), bufPos, dest, offset, read);
        bufPos += read;
        return read;
    }

    private void fill() throws IOException {
        if (inReadFully) return;
        if (byteBuf == null) {
            byteBuf = BufferPool.borrow();
        }

        compact();
        bufLength = bufPos;
        if (lookahead >= 0) {
            if (capped && capRemaining <= 0) return;
            byteBuf[bufLength++] = (byte) lookahead;
            lookahead = -1;
            if (capped) capRemaining--;
        }

        readFromUnderlyingStream();
    }

    byte[] getBuf() {
        Validate.notNull(byteBuf);
        return byteBuf;
    }

    boolean baseReadFully() {
        return inReadFully;
    }

    void resetFullyRead() {
        if (in != null) {
            inReadFully = false;
        }
    }

    @Override
    public int available() throws IOException {
        int buffered = (byteBuf != null) ? (bufLength - bufPos) : 0;
        if (lookahead >= 0 && (!capped || capRemaining > 0)) buffered++;
        if (buffered > 0) {
            return buffered;
        }
        return inReadFully ? 0 : in.available();
    }

    void capRemaining(int newRemaining) {
        capped = true;
        capRemaining = Math.max(0, newRemaining);
    }

    void uncap() {
        capped = false;
    }

    boolean hasMore() throws IOException {
        if (bufPos < bufLength || lookahead >= 0) {
            return true;
        }
        if (inReadFully) {
            return false;
        }

        int next = in.read();
        if (next == -1) {
            inReadFully = true;
            return false;
        }
        lookahead = next;
        return true;
    }

    void setMark() {
        bufMark = bufPos;
    }

    void rewindToMark() throws IOException {
        if (bufMark < 0) {
            throw new IOException("Resetting to invalid mark");
        }
        bufPos = bufMark;
    }

    void clearMark() {
        bufMark = -1;
    }

    private void compact() {
        if (byteBuf == null || bufPos == 0) {
            return;
        }
        int keepFrom = bufMark >= 0 ? bufMark : bufPos;
        if (keepFrom <= 0) {
            return;
        }

        int remaining = bufLength - keepFrom;
        if (remaining > 0) {
            System.arraycopy(byteBuf, keepFrom, byteBuf, 0, remaining);
        }
        bufLength = remaining;
        bufPos -= keepFrom;
        if (bufMark >= 0) {
            bufMark -= keepFrom;
        }
    }

    @Override
    public void close() throws IOException {
        if (in != null) {
            super.close();
        }
        if (byteBuf == null) {
            return;
        }
        BufferPool.release(byteBuf);
        byteBuf = null;
    }

    private void readFromUnderlyingStream() throws IOException {
        int toRead = capped ? Math.min(byteBuf.length - bufLength, capRemaining) : byteBuf.length - bufLength;
        if (toRead <= 0) {
            return;
        }

        int read = in.read(byteBuf, bufLength, toRead);
        if (read > 0) {
            bufLength += read;
            if (capped) {
                capRemaining -= read;
            }

            while (byteBuf.length - bufLength > 0 && (!capped || capRemaining > 0)) {
                try {
                    if (in.available() < 1) {
                        break;
                    }
                } catch (IOException e) {
                    break;
                }

                toRead = capped ? Math.min(byteBuf.length - bufLength, capRemaining) : byteBuf.length - bufLength;
                if (toRead <= 0) {
                    break;
                }

                read = in.read(byteBuf, bufLength, toRead);
                if (read <= 0) {
                    break;
                }

                bufLength += read;
                if (capped) {
                    capRemaining -= read;
                }
            }
        }

        if (read == -1) {
            inReadFully = true;
        }
    }
}