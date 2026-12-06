private static void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    for (int i = 0; i < s.length(); i++) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            appendSpace(sb, spaceAsPlus);
        } else if (c == '%') { // if already a valid escape, pass; otherwise, escape
            if (i < s.length() - 2 && isHex(s.charAt(i + 1)) && isHex(s.charAt(i + 2))) {
                appendEscape(sb, s.charAt(i + 1), s.charAt(i + 2));
                i += 2; // skip the next two characters
            } else {
                appendEscape(sb, '2', '5');
            }
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) { // ascii control, past ascii, or otherwise unsafe
            appendEscape(sb, c);
            if (Character.charCount(c) == 2) i++; // advance past supplemental
        } else {
            appendChar(sb, (char) c);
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

private static void appendEscape(StringBuilder sb, char... chars) throws UnsupportedEncodingException {
    sb.append('%').append(String.valueOf(chars));
}

private static void appendChar(StringBuilder sb, char c) {
    sb.append(c);
}