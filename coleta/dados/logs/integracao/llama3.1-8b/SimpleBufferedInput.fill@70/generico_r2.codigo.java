private void fill() throws IOException {
    if (inReadFully) {
        return;
    }
    
    byte[] buffer = getBuffer();
    compact();
    bufLength = bufPos;
    
    if (lookahead >= 0) {
        if (capped && capRemaining <= 0) {
            return;
        }
        buffer[bufLength++] = (byte) lookahead;
        lookahead = -1;
        if (capped) {
            capRemaining--;
        }
    }
    
    int toRead = capped ? Math.min(buffer.length - bufLength, capRemaining) : buffer.length - bufLength;
    if (toRead <= 0) {
        return;
    }
    
    int read = in.read(buffer, bufLength, toRead);
    if (read > 0) {
        bufLength += read;
        if (capped) {
            capRemaining -= read;
        }
        
        while (buffer.length - bufLength > 0 && (!capped || capRemaining > 0)) {
            try {
                if (in.available() < 1) {
                    break;
                }
            } catch (IOException e) {
                break; // available() is advisory; keep the bytes we've already buffered
            }
            
            toRead = capped ? Math.min(buffer.length - bufLength, capRemaining) : buffer.length - bufLength;
            if (toRead <= 0) {
                break;
            }
            
            read = in.read(buffer, bufLength, toRead);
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

private byte[] getBuffer() {
    if (byteBuf == null) {
        byteBuf = BufferPool.borrow();
    }
    return byteBuf;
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