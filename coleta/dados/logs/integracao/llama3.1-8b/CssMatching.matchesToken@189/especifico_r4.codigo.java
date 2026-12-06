public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.length() == 0 || tokens.length() < value.length()) {
        return false;
    }

    if (tokens.length() == value.length()) {
        return matchesTokenCase(tokens, value, tokenCase);
    }

    return matchesTokenSplit(tokens, value, tokenCase);
}

private static boolean matchesTokenCase(String tokens, String value, TokenCase tokenCase) {
    if (tokenCase == TokenCase.Sensitive) {
        return value.equals(tokens);
    }

    if (tokenCase == TokenCase.UnicodeInsensitive) {
        return value.equalsIgnoreCase(tokens);
    }

    return matchesAsciiRegion(tokens, 0, value);
}

private static boolean matchesTokenSplit(String tokens, String value, TokenCase tokenCase) {
    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < tokens.length(); ) {
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        int start = i;
        if (start == tokens.length()) {
            return false;
        }

        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        if (i - start == value.length()) {
            return matchesTokenCase(tokens, start, value, unicodeInsensitive);
        }
    }

    return false;
}

private static boolean matchesTokenCase(String tokens, int start, String value, boolean unicodeInsensitive) {
    for (int i = 0; i < value.length(); i++) {
        if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i))) {
            return false;
        }
    }
    return true;
}

public static boolean matchesTokenSplit(String tokens, String value, TokenCase tokenCase) {
    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < tokens.length(); ) {
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        int start = i;
        if (start == tokens.length()) {
            return false;
        }

        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        if (i - start == value.length()) {
            return matchesTokenCase(tokens, start, value, unicodeInsensitive);
        }
    }

    return false;
}

public static boolean hasClass(Node context, Element element, String name) {
    if (element.attributesSize() == 0 || name.isEmpty()) {
        return false;
    }

    String classes = isHtmlElement(context, element) ?
            element.attributes().getIgnoreCase("class") : element.attributes().get("class");

    TokenCase tokenCase = isQuirksMode(context) ? TokenCase.AsciiInsensitive : TokenCase.Sensitive;

    return matchesToken(classes, name, tokenCase);
}

public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.length() == 0 || tokens.length() < value.length()) {
        return false;
    }

    if (tokens.length() == value.length()) {
        return matchesTokenCase(tokens, value, tokenCase);
    }

    return matchesTokenSplit(tokens, value, tokenCase);
}

private static boolean matchesTokenCase(String tokens, String value, TokenCase tokenCase) {
    if (tokenCase == TokenCase.Sensitive) {
        return value.equals(tokens);
    }

    if (tokenCase == TokenCase.UnicodeInsensitive) {
        return value.equalsIgnoreCase(tokens);
    }

    return matchesAsciiRegion(tokens, 0, value);
}

private static boolean matchesTokenSplit(String tokens, String value, TokenCase tokenCase) {
    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < tokens.length(); ) {
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        int start = i;
        if (start == tokens.length()) {
            return false;
        }

        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        if (i - start == value.length()) {
            return matchesTokenCase(tokens, start, value, unicodeInsensitive);
        }
    }

    return false;
}

private static boolean matchesTokenCase(String tokens, int start, String value, boolean unicodeInsensitive) {
    for (int i = 0; i < value.length(); i++) {
        if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i))) {
            return false;
        }
    }
    return true;
}

public static boolean matchesTokenSplit(String tokens, String value, TokenCase tokenCase) {
    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < tokens.length(); ) {
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        int start = i;
        if (start == tokens.length()) {
            return false;
        }

        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        if (i - start == value.length()) {
            return matchesTokenCase(tokens, start, value, unicodeInsensitive);
        }
    }

    return false;
}

public static boolean hasClass(Node context, Element element, String name) {
    if (element.attributesSize() == 0 || name.isEmpty()) {
        return false;
    }

    String classes = isHtmlElement(context, element) ?
            element.attributes().getIgnoreCase("class") : element.attributes().get("class");

    TokenCase tokenCase = isQuirksMode(context) ? TokenCase.AsciiInsensitive : TokenCase.Sensitive;

    return matchesToken(classes, name, tokenCase);
}