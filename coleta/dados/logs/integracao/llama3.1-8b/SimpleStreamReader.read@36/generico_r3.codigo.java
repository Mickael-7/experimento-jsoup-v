@Override
public int read(char[] charArray, int off, int len) throws IOException {
    Validate.notNull(byteBuf); // can't read after close

    CharBuffer charBuf = createCharBuffer(charArray, off, len);

    boolean readFully = false;
    while (true) {
        CoderResult result = decoder.decode(byteBuf, charBuf, readFully);
        if (result.isUnderflow()) {
            if (readFully || !charBuf.hasRemaining() || (charBuf.position() > 0) && !hasAvailableBytes()) {
                break;
            }
            int read = bufferUp();
            if (read < 0) {
                readFully = true;
                if ((charBuf.position() == 0) && (!byteBuf.hasRemaining())) {
                    break;
                }
            }
            continue;
        }
        if (result.isOverflow()) break;
        result.throwException();
    }

    if (readFully) decoder.reset();
    return getReadPosition(charBuf);
}

private CharBuffer createCharBuffer(char[] charArray, int off, int len) {
    CharBuffer charBuf = CharBuffer.wrap(charArray, off, len);
    return charBuf.position() > 0 ? charBuf.slice() : charBuf;
}

private int getReadPosition(CharBuffer charBuf) {
    if (charBuf.position() == 0) {
        return readFully() ? -1 : 0; // 0 if there was a surrogate and reader tried to read only 1.
    }
    return charBuf.position();
}

private boolean readFully() {
    return decoderThrowsException() && !byteBuf.hasRemaining();
}

private boolean decoderThrowsException() {
    return decoder instanceof CharsetDecoder.ThrowsException;
}