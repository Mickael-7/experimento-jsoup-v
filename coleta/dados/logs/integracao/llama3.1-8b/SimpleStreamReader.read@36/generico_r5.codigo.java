private int read(char[] charArray, int off, int len) throws IOException {
    Validate.notNull(byteBuf); // can't read after close
    CharBuffer charBuf = CharBuffer.wrap(charArray, off, len);
    if (charBuf.position() != 0) charBuf = charBuf.slice();

    boolean readFully = false;
    while (true) {
        CoderResult result = decoder.decode(byteBuf, charBuf, readFully);
        if (result.isUnderflow()) {
            if (readFully || !charBuf.hasRemaining() || (charBuf.position() > 0) && !hasAvailableBytes())
                break;
            int read = bufferUp();
            if (read < 0) {
                readFully = true;
                if ((charBuf.position() == 0) && (!byteBuf.hasRemaining()))
                    break;
            }
            continue;
        }
        if (result.isOverflow()) break;
        result.throwException();
    }

    if (readFully) decoder.reset();
    if (charBuf.position() == 0) {
        return readFully ? -1 : 0; // 0 if there was a surrogate and reader tried to read only 1.
    }
    return charBuf.position();
}

private int readFully(char[] charArray, int off, int len) throws IOException {
    Validate.notNull(byteBuf); // can't read after close
    CharBuffer charBuf = CharBuffer.wrap(charArray, off, len);
    if (charBuf.position() != 0) charBuf = charBuf.slice();

    while (true) {
        CoderResult result = decoder.decode(byteBuf, charBuf, true);
        if (result.isUnderflow()) {
            if (!charBuf.hasRemaining() || (charBuf.position() > 0) && !hasAvailableBytes())
                break;
            int read = bufferUp();
            if (read < 0) break;
            continue;
        }
        if (result.isOverflow()) break;
        result.throwException();
    }

    if (charBuf.position() == 0) {
        return -1;
    }
    return charBuf.position();
}

private int readAvailable(char[] charArray, int off, int len) throws IOException {
    Validate.notNull(byteBuf); // can't read after close
    CharBuffer charBuf = CharBuffer.wrap(charArray, off, len);
    if (charBuf.position() != 0) charBuf = charBuf.slice();

    if (!charBuf.hasRemaining()) return 0;

    int read = bufferUp();
    if (read < 0) return read;

    CoderResult result = decoder.decode(byteBuf, charBuf, false);
    if (result.isOverflow()) return read;

    return charBuf.position();
}

public int read(char[] charArray, int off, int len) throws IOException {
    if (len == 0) return 0;

    int available = readAvailable(charArray, off, len);
    if (available > 0) return available;

    int fullyRead = readFully(charArray, off, len);
    if (fullyRead > 0) return fullyRead;

    return 0;
}