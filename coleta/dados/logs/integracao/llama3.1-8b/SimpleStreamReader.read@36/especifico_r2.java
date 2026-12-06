package org.jsoup.internal;

import org.jsoup.helper.Validate;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;

import static org.jsoup.internal.SimpleBufferedInput.BufferPool;

/**
 A simple decoding InputStreamReader that recycles internal buffers.
 */
public class SimpleStreamReader extends Reader {
    private final InputStream in;
    private final CharsetDecoder decoder;
    private @Nullable ByteBuffer byteBuf; // null after close

    public SimpleStreamReader(InputStream in, Charset charset) {
        this.in = in;
        this.decoder = charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPLACE)
            .onUnmappableCharacter(CodingErrorAction.REPLACE);
        byte[] buf = BufferPool.borrow(); // shared w/ SimpleBufferedInput, ControllableInput
        byteBuf = ByteBuffer.wrap(buf);
        byteBuf.flip(); // limit(0)
    }

    @Override
    public int read(char[] charArray, int off, int len) throws IOException {
        Validate.notNull(byteBuf); // can't read after close
        CharBuffer charBuf = CharBuffer.wrap(charArray, off, len);
        if (charBuf.position() != 0) charBuf = charBuf.slice();

        int bytesRead = fillCharBuffer(charBuf);
        if (bytesRead < 0) {
            decoder.reset();
            return bytesRead;
        }

        return bytesRead;
    }

    private int fillCharBuffer(CharBuffer charBuf) throws IOException {
        int availableBytes = getAvailableBytes();
        if (availableBytes == 0) return -1;

        CharBuffer newCharBuf = decodeAvailableBytes(charBuf, availableBytes);
        if (newCharBuf == null) {
            if (hasMoreAvailableBytes()) {
                refillBuffer();
                return fillCharBuffer(charBuf);
            }
            return -1;
        }

        return newCharBuf.position();
    }

    private int getAvailableBytes() throws IOException {
        int available = in.available();
        if (available == 0) {
            refillBuffer();
            return getAvailableBytes();
        }
        return available;
    }

    private CharBuffer decodeAvailableBytes(CharBuffer charBuf, int availableBytes) throws IOException {
        CoderResult result = decoder.decode(byteBuf, charBuf, true);
        if (result.isUnderflow()) {
            if (charBuf.position() > 0 || !hasMoreAvailableBytes())
                return null;
            refillBuffer();
            return decodeAvailableBytes(charBuf, availableBytes);
        }
        if (result.isOverflow()) {
            if (hasMoreAvailableBytes()) {
                refillBuffer();
                return decodeAvailableBytes(charBuf, availableBytes);
            }
            return charBuf;
        }
        result.throwException();
        return charBuf;
    }

    private boolean hasMoreAvailableBytes() throws IOException {
        return in.available() > 0;
    }

    private void refillBuffer() throws IOException {
        byteBuf.compact();
        int read = in.read(byteBuf.array(), byteBuf.arrayOffset() + byteBuf.position(), byteBuf.remaining());
        byteBuf.position(byteBuf.position() + read);
        byteBuf.flip();
    }

    private boolean hasAvailableBytes() {
        try {
            return in.available() > 0;
        } catch (IOException e) {
            return false; // available() is advisory; a real read can still consume buffered bytes or reach EOF
        }
    }

    private int bufferUp() throws IOException {
        assert byteBuf != null; // already validated ^
        byteBuf.compact();
        try {
            int pos = byteBuf.position();
            int remaining = (byteBuf.limit() - pos);
            int read = in.read(byteBuf.array(), byteBuf.arrayOffset() + pos, remaining);
            if (read < 0) return read;
            if (read == 0) throw new IOException("Underlying input stream returned zero bytes");
            byteBuf.position(pos + read);
        } finally {
            byteBuf.flip();
        }
        return byteBuf.remaining();
    }

    @Override
    public void close() throws IOException {
        if (byteBuf == null) return;
        BufferPool.release(byteBuf.array());
        byteBuf = null;
        in.close();
    }
}
