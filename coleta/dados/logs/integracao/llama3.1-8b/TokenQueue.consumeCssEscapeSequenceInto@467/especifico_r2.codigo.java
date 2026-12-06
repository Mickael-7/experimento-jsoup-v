private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    StringBuilder hexDigits = new StringBuilder();
    boolean continuation = false;

    do {
        if (isEmpty()) {
            break;
        }

        char c = consume();
        if (StringUtil.isHexDigit(c)) {
            hexDigits.append(c);
            continuation = true;
        } else {
            continuation = false;
            if (c == Esc) {
                out.append(c);
            } else if (c == Unicode_Null) {
                out.append(Replacement);
            } else {
                out.append(c);
            }
        }
    } while (continuation);

    if (hexDigits.length() > 0) {
        int codePoint;
        try {
            codePoint = Integer.parseInt(hexDigits.toString(), 16);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid escape sequence: " + hexDigits.toString(), e);
        }
        if (isValidCodePoint(codePoint)) {
            out.appendCodePoint(codePoint);
        } else {
            out.append(Replacement);
        }
    }
}

private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    char c = current();
    if (c == Esc) {
        advance();
        if (!isEmpty() && StringUtil.isHexDigit(current())) {
            consumeCssEscapeSequenceBody(out);
        } else {
            out.append(c);
        }
    } else {
        out.append(c);
    }
}

private void consumeCssEscapeSequenceBody(StringBuilder out) {
    StringBuilder hexDigits = new StringBuilder();
    do {
        if (isEmpty()) {
            break;
        }

        char c = consume();
        if (StringUtil.isHexDigit(c)) {
            hexDigits.append(c);
        } else {
            if (isValidCodePoint(Integer.parseInt(hexDigits.toString(), 16))) {
                out.appendCodePoint(Integer.parseInt(hexDigits.toString(), 16));
            } else {
                out.append(Replacement);
            }
            break;
        }
    } while (true);
}

private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    char c = current();
    if (c == Esc) {
        advance();
        if (!isEmpty() && StringUtil.isHexDigit(current())) {
            consumeCssEscapeSequenceBody(out);
        } else {
            out.append(c);
        }
    } else {
        out.append(c);
    }
}

private void consumeCssEscapeSequenceBody(StringBuilder out) {
    StringBuilder hexDigits = new StringBuilder();
    boolean continuation = false;

    do {
        if (isEmpty()) {
            break;
        }

        char c = current();
        if (StringUtil.isHexDigit(c)) {
            hexDigits.append(c);
            continuation = true;
        } else {
            continuation = false;
            if (isValidCodePoint(Integer.parseInt(hexDigits.toString(), 16))) {
                out.appendCodePoint(Integer.parseInt(hexDigits.toString(), 16));
            } else {
                out.append(Replacement);
            }
        }
        advance();
    } while (continuation);
}