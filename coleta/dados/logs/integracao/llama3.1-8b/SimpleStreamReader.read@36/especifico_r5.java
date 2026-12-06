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

    int count = 0;
    while (charBuf.hasRemaining()) {
        if (charBuf.position() == 0) {
            count += readFully(charBuf, false);
        } else {
            count += readIncomplete(charBuf);
        }
    }

    if (count == 0) {
        if (hasAvailableBytes()) {
            int read = bufferUp();
            if (read < 0) {
                if (count == 0 && (charBuf.position() == 0) && (!byteBuf.hasRemaining()))
                    return -1;
            } else {
                count += read;
            }
        }
    }

    if (count > 0) decoder.reset();
    if (charBuf.position() == 0) {
        return count == 0 ? -1 : 0;
    }
    return count;
}

    private int readFully(CharBuffer charBuf, boolean readFully) throws IOException {
    CoderResult result = decoder.decode(byteBuf, charBuf, readFully);
    if (result.isUnderflow()) {
        if (readFully || !charBuf.hasRemaining() || (charBuf.position() > 0) && !hasAvailableBytes())
            return -1;
        int read = bufferUp();
        if (read < 0) {
            readFully = true;
            if ((charBuf.position() == 0) && (!byteBuf.hasRemaining()))
                return -1;
        }
    } else if (result.isOverflow()) {
        return 0;
    } else {
        result.throwException();
    }
    return 0;
}

    private int read(CharBuffer charBuf) throws IOException {
    Validate.notNull(byteBuf); // can't read after close
    CoderResult result = decoder.decode(byteBuf, charBuf, false);
    if (result.isUnderflow()) {
        if (!charBuf.hasRemaining() || (charBuf.position() > 0) && !hasAvailableBytes())
            return -1;
        int read = bufferUp();
        if (read < 0) {
            if ((charBuf.position() == 0) && (!byteBuf.hasRemaining()))
                return -1;
        }
    } else if (result.isOverflow()) {
        return 0;
    } else {
        result.throwException();
    }
    return 0;
}

    private int readIncomplete(CharBuffer charBuf) throws IOException {
    CoderResult result = decoder.decode(byteBuf, charBuf, false);
    if (result.isOverflow()) return 0;
    result.throwException();
    return 0;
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
