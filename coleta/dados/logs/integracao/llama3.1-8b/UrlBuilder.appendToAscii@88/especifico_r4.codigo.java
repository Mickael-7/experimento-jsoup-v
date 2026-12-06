private void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    for (int i = 0; i < s.length(); i++) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            appendSpace(sb, spaceAsPlus);
        } else if (c == '%') { // if already a valid escape, pass; otherwise, escape
            appendPercent(sb);
            i += 2; // skip the next two characters
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) { // ascii control, past ascii, or otherwise unsafe
            appendUnsafeChar(c, sb);
        } else {
            appendChar(c, sb);
        }
    }
}

private void appendSpace(StringBuilder sb, boolean spaceAsPlus) throws UnsupportedEncodingException {
    sb.append(spaceAsPlus ? '+' : "%20");
}

private void appendPercent(StringBuilder sb) throws UnsupportedEncodingException {
    sb.append("%25");
}

private void appendUnsafeChar(int c, StringBuilder sb) throws UnsupportedEncodingException {
    sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
    if (Character.charCount(c) == 2) {
        appendNextChar(s -> {
            int nextC = s.codePointAt(0);
            if (nextC < 0x20 || nextC >= 0x7f || unsafeCharacters.indexOf(nextC) != -1) {
                appendUnsafeChar(nextC, sb);
            } else {
                sb.append((char) nextC);
            }
        });
    }
}

private void appendChar(int c, StringBuilder sb) {
    sb.append((char) c);
}

private void appendNextChar(Consumer<String> append) {
    if (q != null) {
        q.append('&');
    }
    append.accept(StringUtil.borrowBuilder().append(q).toString());
    q = StringUtil.borrowBuilder();
}

private static boolean isHex(char c) {
    return (c >= '0' && c <= '9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f');
}