private int readFully(CharBuffer charBuf, ByteBuffer byteBuf, CharsetDecoder decoder) throws IOException {
    CoderResult result = decoder.decode(byteBuf, charBuf, true);
    if (result.isUnderflow()) {
        if (!charBuf.hasRemaining() || (charBuf.position() > 0) && !hasAvailableBytes())
            return -1;
        int read = bufferUp();
        if (read < 0) return -1;
        return readFully(charBuf, byteBuf, decoder);
    }
    if (result.isOverflow()) return 0;
    result.throwException();
    return 0;
}

private int readSome(CharBuffer charBuf, ByteBuffer byteBuf, CharsetDecoder decoder) throws IOException {
    CoderResult result = decoder.decode(byteBuf, charBuf, false);
    if (result.isUnderflow()) {
        int read = bufferUp();
        if (read < 0) return -1;
        return readSome(charBuf, byteBuf, decoder);
    }
    if (result.isOverflow()) return charBuf.position();
    result.throwException();
    return charBuf.position();
}

@Override
public int read(char[] charArray, int off, int len) throws IOException {
    Validate.notNull(byteBuf); // can't read after close
    CharBuffer charBuf = CharBuffer.wrap(charArray, off, len);
    if (charBuf.position() != 0) charBuf = charBuf.slice();

    int bytesRead = 0;
    while (bytesRead < len) {
        int read = readSome(charBuf, byteBuf, decoder);
        if (read == -1) break;
        bytesRead += read;
        if (bytesRead >= len) break;
        charBuf.position(len - bytesRead);
    }

    if (charBuf.position() == 0) {
        return bytesRead == len ? -1 : 0; // 0 if there was a surrogate and reader tried to read only 1.
    }
    return bytesRead;
}