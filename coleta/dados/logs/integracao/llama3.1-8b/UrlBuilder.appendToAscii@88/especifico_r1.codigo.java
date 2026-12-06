private void encodeQuery(String query, StringBuilder sb) throws UnsupportedEncodingException {
    for (int i = 0; i < query.length(); i++) {
        int c = query.codePointAt(i);
        if (c == ' ') {
            sb.append('%20');
        } else if (c == '%') { // if already a valid escape, pass; otherwise, escape
            if (i < query.length() - 2 && isHex(query.charAt(i + 1)) && isHex(query.charAt(i + 2))) {
                sb.append('%').append(query.charAt(i + 1)).append(query.charAt(i + 2));
                i += 2; // skip the next two characters
            } else {
                sb.append('%25');
            }
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) { // ascii control, past ascii, or otherwise unsafe
            sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
            if (Character.charCount(c) == 2) i++; // advance past supplemental
        } else {
            sb.append((char) c);
        }
    }
}

private void appendQuery(String query, StringBuilder sb, boolean spaceAsPlus) throws UnsupportedEncodingException {
    if (spaceAsPlus) {
        sb.append('?');
    } else {
        sb.append('?');
        encodeQuery(query, sb);
    }
}

private void appendFragment(String fragment, StringBuilder sb) throws UnsupportedEncodingException {
    if (fragment != null) {
        sb.append('#');
        encodeQuery(fragment, sb);
    }
}

void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    for (int i = 0; i < s.length(); i++) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            sb.append(spaceAsPlus ? '+' : "%20");
        } else if (c == '%') { // if already a valid escape, pass; otherwise, escape
            sb.append('%25');
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) { // ascii control, past ascii, or otherwise unsafe
            sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
            if (Character.charCount(c) == 2) i++; // advance past supplemental
        } else {
            sb.append((char) c);
        }
    }
}