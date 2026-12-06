/**
 * Given a CSS identifier (such as a tag, ID, or class), escape any CSS special characters that would otherwise not be
 * valid in a selector.
 *
 * @see <a href="https://www.w3.org/TR/cssom-1/#serialize-an-identifier">CSS Object Model, serialize an identifier</a>
 */
public static String escapeCssIdentifier(String in) {
    if (in.isEmpty()) {
        return in;
    }

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        q.advance();
        if (q.isEmpty()) {
            // If the character is the first character and is a "-" (U+002D), and there is no second character, then
            // the escaped character.
            appendEscaped(out, Hyphen_Minus);
        } else {
            out.append(Hyphen_Minus);

            char secondChar = q.current();
            if (StringUtil.isDigit(secondChar)) {
                // If the character is the second character and is in the range [0-9] (U+0030 to U+0039) and the
                // first character is a "-" (U+002D), then the character escaped as code point.
                appendEscapedCodepoint(out, q.consume());
            }
        }
    } else if (StringUtil.isDigit(firstChar)) {
        // If the character is the first character and is in the range [0-9] (U+0030 to U+0039), then the character
        // escaped as code point.
        appendEscapedCodepoint(out, q.consume());
    }

    // Consume and escape the rest of the identifier
    consumeEscapedCssIdentifier(q, out, CssIdentifierChars);

    q.close();
    return StringUtil.releaseBuilder(out);
}

private static void consumeEscapedCssIdentifier(TokenQueue q, StringBuilder out, char... matches) {
    while (!q.isEmpty()) {
        char c = q.current();
        if (c == Esc) {
            q.advance();
            if (!q.isEmpty()) {
                out.append(q.consume());
            } else {
                break;
            }
        } else if (matchesCssIdentifier(matches)) {
            out.append(c);
            q.advance();
        } else {
            break;
        }
    }
}

private static boolean matchesCssIdentifier(char... matches) {
    return matchesWord() || q.matchesAny(matches);
}

private static TokenQueue q = new TokenQueue(in);