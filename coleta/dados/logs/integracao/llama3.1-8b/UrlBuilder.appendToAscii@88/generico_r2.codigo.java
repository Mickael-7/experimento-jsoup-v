private static void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        if (c == ' ') {
            sb.append(spaceAsPlus ? '+' : "%20");
        } else if (c == '%') {
            if (i < s.length() - 2 && isHex(s.charAt(i + 1)) && isHex(s.charAt(i + 2))) {
                sb.append('%').append(s.charAt(i + 1)).append(s.charAt(i + 2));
                i += 2; // skip the next two characters
            } else {
                sb.append("%25");
            }
        } else if (!isAscii(c)) {
            sb.append(URLEncoder.encode(new String(new char[]{c}), UTF_8.name()));
        } else {
            sb.append(c);
        }
    }
}

private static boolean isAscii(char c) {
    return c >= 0x20 && c < 0x7f;
}