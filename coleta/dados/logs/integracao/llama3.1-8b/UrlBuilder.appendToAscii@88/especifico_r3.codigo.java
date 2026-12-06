private void normalizePath(String s, StringBuilder sb) {
    for (int i = 0; i < s.length(); i++) {
        int c = s.codePointAt(i);
        if (c == ' ') {
            sb.append("%20");
        } else if (c < 0x20 || c >= 0x7f || unsafeCharacters.indexOf(c) != -1) {
            sb.append(URLEncoder.encode(new String(Character.toChars(c)), UTF_8.name()));
            if (Character.charCount(c) == 2) i++;
        } else {
            sb.append((char) c);
        }
    }
}

private void normalizeKeyVal(Connection.KeyVal kv, StringBuilder sb) throws UnsupportedEncodingException {
    sb
        .append(URLEncoder.encode(kv.key(), UTF_8.name()))
        .append('=')
        .append(URLEncoder.encode(kv.value(), UTF_8.name()));
}

private void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    for (int i = 0; i < s.length(); i++) {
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
        } else {
            sb.append((char) c);
        }
    }
}

private boolean isHex(char c) {
    return (c >= '0' && c <= '9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f');
}

URL build() {
    try {
        URI uri = new URI(
            u.getProtocol(),
            u.getUserInfo(),
            IDN.toASCII(decodePart(u.getHost())), 
            u.getPort(),
            null, null, null 
        );

        StringBuilder normUrl = StringUtil.borrowBuilder().append(uri.toASCIIString());
        appendToPath(u.getPath(), normUrl);
        if (q != null) {
            normUrl.append('?');
            String query = StringUtil.releaseBuilder(q);
            q = null;
            appendQuery(query, normUrl);
        }
        if (u.getRef() != null) {
            normUrl.append('#');
            appendToAscii(u.getRef(), false, normUrl);
        }
        u = new URL(StringUtil.releaseBuilder(normUrl));
        return u;
    } catch (MalformedURLException | URISyntaxException | UnsupportedEncodingException e) {
        // we assert here so that any incomplete normalization issues can be caught in devel. but in practise,
        // the remote end will be able to handle it, so in prod we just pass the original URL.
        // The UnsupportedEncodingException would never happen as always UTF8
        assert Validate.assertFail(e.toString());
        return u;
    }
}

void appendToPath(String s, StringBuilder sb) {
    normalizePath(s, sb);
}

void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    // implementação remanescente do método original
}

void appendQuery(String s, StringBuilder sb) throws UnsupportedEncodingException {
    for (Connection.KeyVal kv : q) {
        normalizeKeyVal(kv, sb);
        sb.append('&');
    }
}

void appendToAscii(String s, boolean spaceAsPlus, StringBuilder sb) throws UnsupportedEncodingException {
    // implementação remanescente do método original
}

void appendKeyVal(Connection.KeyVal kv) throws UnsupportedEncodingException {
    if (q == null)
        q = StringUtil.borrowBuilder();
    else
        q.append('&');
    appendKeyValHelper(kv, q);
}

private void appendKeyValHelper(Connection.KeyVal kv, StringBuilder sb) throws UnsupportedEncodingException {
    normalizeKeyVal(kv, sb);
}