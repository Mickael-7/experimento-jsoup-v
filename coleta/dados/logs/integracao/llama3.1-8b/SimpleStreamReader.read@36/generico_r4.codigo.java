private int readFully(CharBuffer charBuf) throws IOException {
    while (true) {
        CoderResult result = decoder.decode(byteBuf, charBuf, true);
        if (result.isUnderflow()) {
            int read = bufferUp();
            if (read < 0) break;
            continue;
        }
        if (result.isOverflow()) break;
        result.throwException();
    }
    return charBuf.position();
}

@Override
public int read(char[] charArray, int off, int len) throws IOException {
    Validate.notNull(byteBuf); // can't read after close
    CharBuffer charBuf = CharBuffer.wrap(charArray, off, len);
    if (charBuf.position() != 0) charBuf = charBuf.slice();

    if (charBuf.hasRemaining()) {
        return readFully(charBuf);
    } else {
        return 0;
    }
}