private static void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    int i = 0;
    while (i < s.length()) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            if (spaceAsPlus) {
                appendChar(sb, '+');
            } else {
                appendChar(sb, '%');
                appendChar(sb, '2');
                appendChar(sb, '0');
            }
            i += Character.charCount(c);
        } else if (c == '%') {
            if (i + 2 < s.length() && isHex(s.charAt(i + 1)) && isHex(s.charAt(i + 2))) {
                appendChar(sb, '%');
                appendChar(sb, s.charAt(i + 1));
                appendChar(sb, s.charAt(i + 2));
                i += 3; // saltar os próximos três caracteres
            } else {
                appendChar(sb, '%');
                appendChar(sb, '2');
                appendChar(sb, '5');
            }
            i += Character.charCount(c);
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) {
            appendEncodedChar(sb, c);
            if (Character.charCount(c) == 2) {
                i += 2; // avançar para o caractere subsequente
            }
        } else {
            appendChar(sb, (char) c);
            i += Character.charCount(c);
        }
    }
}

private static void appendChar(StringBuilder sb, char c) {
    sb.append(c);
}

private static void appendEncodedChar(StringBuilder sb, int c) throws UnsupportedEncodingException {
    sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
}

private static void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    int i = 0;
    while (i < s.length()) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            if (spaceAsPlus) {
                appendChar(sb, '+');
            } else {
                appendChar(sb, '%');
                appendChar(sb, '2');
                appendChar(sb, '0');
            }
            i += Character.charCount(c);
        } else if (c == '%') {
            if (i + 2 < s.length() && isHex(s.charAt(i + 1)) && isHex(s.charAt(i + 2))) {
                appendChar(sb, '%');
                appendChar(sb, s.charAt(i + 1));
                appendChar(sb, s.charAt(i + 2));
                i += 3; // saltar os próximos três caracteres
            } else {
                appendChar(sb, '%');
                appendChar(sb, '2');
                appendChar(sb, '5');
            }
            i += Character.charCount(c);
        } else if (unsafeCharacters.indexOf(c) != -1) {
            appendEncodedChar(sb, c);
            i += Character.charCount(c);
        } else {
            appendChar(sb, (char) c);
            i += Character.charCount(c);
        }
    }
}

private static void appendChar(StringBuilder sb, char c) {
    sb.append(c);
}

private static void appendEncodedChar(StringBuilder sb, int c) throws UnsupportedEncodingException {
    sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
}

private static void appendChar(StringBuilder sb, char c) {
    sb.append(c);
}

private static void appendEncodedChar(StringBuilder sb, int c) throws UnsupportedEncodingException {
    sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
}