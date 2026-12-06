private void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    int i = 0;
    while (i < s.length()) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            sb.append(spaceAsPlus ? '+' : "%20");
            i += Character.charCount(c);
        } else if (c == '%') { // if already a valid escape, pass; otherwise, escape
            if (i < s.length() - 1 && isHex(s.charAt(i + 1)) && i < s.length() - 2 && isHex(s.charAt(i + 2))) {
                sb.append('%').append(s.charAt(i + 1)).append(s.charAt(i + 2));
                i += 3; // skip the next three characters
            } else {
                sb.append("%25");
                i += Character.charCount(c);
            }
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) { // ascii control, past ascii, or otherwise unsafe
            sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
            i += Character.charCount(c);
        } else {
            sb.append((char) c);
            i += Character.charCount(c);
        }
    }
}