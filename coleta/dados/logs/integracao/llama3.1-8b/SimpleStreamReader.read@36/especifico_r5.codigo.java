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