private static final String UTF_8 = "UTF-8";

private static void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    for (int i = 0; i < s.length(); i++) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            appendSpace(sb, spaceAsPlus);
        } else if (c == '%') { 
            appendPercent(sb, s, i);
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf((char) c) != -1) {
            appendUnsafeChar(sb, c);
        } else {
            appendChar(sb, c);
        }
    }
}

private static void appendSpace(StringBuilder sb, boolean spaceAsPlus) throws UnsupportedEncodingException {
    if (spaceAsPlus) {
        sb.append('+');
    } else {
        sb.append("%20");
    }
}

private static void appendPercent(StringBuilder sb, String s, int i) throws UnsupportedEncodingException {
    if (i < s.length() - 2 && isHex(s.charAt(i + 1)) && isHex(s.charAt(i + 2))) {
        sb.append('%').append(s.charAt(i + 1)).append(s.charAt(i + 2));
        i += 2; // skip the next two characters
    } else {
        sb.append("%25");
    }
}

private static void appendChar(StringBuilder sb, int c) {
    sb.append((char) c);
}

private static void appendUnsafeChar(StringBuilder sb, int c) throws UnsupportedEncodingException {
    sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8));
    if (Character.charCount(c) == 2) {
        // advance past supplemental
    }
}