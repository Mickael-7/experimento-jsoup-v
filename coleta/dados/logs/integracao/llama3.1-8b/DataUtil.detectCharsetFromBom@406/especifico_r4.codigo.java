private static CharsetDoc detectCharsetFromBom(ControllableInputStream input) throws IOException {
    // Reset input to beginning
    input.reset();
    
    // Mark input to allow for rewind
    input.mark(4);
    
    // Read the first 4 bytes
    byte[] bom = new byte[4];
    input.read(bom);
    
    // Check for UTF-8 BOM
    if (bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
        return detectUTF8(input);
    }
    
    // Check for UTF-16 BOM
    if (bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF || bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE) {
        return detectUTF16(input);
    }
    
    // Check for UTF-32 BOM
    if (bom[0] == 0x00 && bom[1] == 0x00 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF || 
        bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE && bom[2] == 0x00 && bom[3] == 0x00) {
        return detectUTF32(input);
    }
    
    // If no BOM found, return null
    return null;
}

private static CharsetDoc detectUTF8(ControllableInputStream input) throws IOException {
    // Consume the UTF-8 BOM
    input.mark(3);
    input.read(new byte[3]);
    
    // Return UTF-8 charset
    return new CharsetDoc(Charset.forName("UTF-8"), null, input);
}

private static CharsetDoc detectUTF16(ControllableInputStream input) throws IOException {
    // Reset input to beginning
    input.reset();
    
    // Try to read a UTF-16 byte order marker
    input.mark(2);
    byte[] bom = new byte[2];
    input.read(bom);
    
    // Check for big-endian UTF-16
    if (bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF) {
        return new CharsetDoc(Charset.forName("UTF-16BE"), null, input);
    }
    
    // Check for little-endian UTF-16
    if (bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE) {
        return new CharsetDoc(Charset.forName("UTF-16LE"), null, input);
    }
    
    // If no UTF-16 BOM found, return null
    return null;
}

private static CharsetDoc detectUTF32(ControllableInputStream input) throws IOException {
    // Reset input to beginning
    input.reset();
    
    // Try to read a UTF-32 byte order marker
    input.mark(4);
    byte[] bom = new byte[4];
    input.read(bom);
    
    // Check for big-endian UTF-32
    if (bom[0] == 0x00 && bom[1] == 0x00 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF) {
        return new CharsetDoc(Charset.forName("UTF-32BE"), null, input);
    }
    
    // Check for little-endian UTF-32
    if (bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE && bom[2] == 0x00 && bom[3] == 0x00) {
        return new CharsetDoc(Charset.forName("UTF-32LE"), null, input);
    }
    
    // If no UTF-32 BOM found, return null
    return null;
}