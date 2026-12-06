private static void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    appendToAsciiInternal(s, spaceAsPlus, sb);
}

private static void appendToAsciiInternal(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    for (int i = 0; i < s.length(); i++) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            sb.append(spaceAsPlus ? '+' : "%20");
        } else if (c == '%') {
            if (i < s.length() - 2 && isHex(s.charAt(i + 1)) && isHex(s.charAt(i + 2))) {
                sb.append('%').append(s.charAt(i + 1)).append(s.charAt(i + 2));
                i += 2; // skip the next two characters
            } else {
                sb.append("%25");
            }
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) {
            sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
            if (Character.charCount(c) == 2) i++; // advance past supplemental
        } else {
            sb.append((char) c);
        }
    }
}