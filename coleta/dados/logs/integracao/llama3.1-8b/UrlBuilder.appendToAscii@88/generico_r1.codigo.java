private void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    int i = 0;
    while (i < s.length()) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            sb.append(spaceAsPlus ? '+' : "%20");
        } else if (c == '%') {
            if (i < s.length() - 2 && isHex(s.charAt(i + 1)) && isHex(s.charAt(i + 2))) {
                sb.append('%').append(s.charAt(i + 1)).append(s.charAt(i + 2));
                i += 2;
            } else {
                sb.append("%25");
            }
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) {
            sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
            if (Character.charCount(c) == 2) {
                i++; // advance past supplemental
            }
        } else {
            sb.append((char) c);
        }
        i += Character.charCount(c);
    }
}

private int calculateNextIndex(int i, int c) {
    if (Character.charCount(c) == 2) {
        return i + 2;
    } else {
        return i + 1;
    }
}

private void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    int i = 0;
    while (i < s.length()) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            sb.append(spaceAsPlus ? '+' : "%20");
        } else if (c == '%') {
            if (i < s.length() - 2 && isHex(s.charAt(i + 1)) && isHex(s.charAt(i + 2))) {
                sb.append('%').append(s.charAt(i + 1)).append(s.charAt(i + 2));
                i = calculateNextIndex(i, c);
            } else {
                sb.append("%25");
            }
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) {
            sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
            i = calculateNextIndex(i, c);
        } else {
            sb.append((char) c);
        }
    }
}