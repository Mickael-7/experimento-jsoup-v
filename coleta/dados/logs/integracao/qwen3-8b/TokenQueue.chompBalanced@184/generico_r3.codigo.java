    private String chompBalanced(char open, char close, int depth) {
        StringBuilder accum = StringUtil.borrowBuilder();
        char prev = 0;
        boolean inSingle = false;
        boolean inDouble = false;
        boolean inRegexQE = false;
        reader.mark();

        do {
            if (isEmpty()) break;
            char c = consume();

            if (prev == Esc) {
                if (c == 'Q') inRegexQE = true;
                else if (c == 'E') inRegexQE = false;
                accum.append(c);
            } else {
                if (c == '\'' && c != open && !inDouble) {
                    inSingle = !inSingle;
                } else if (c == '"' && c != open && !inSingle) {
                    inDouble = !inDouble;
                }

                if (inSingle || inDouble || inRegexQE) {
                    accum.append(c);
                } else if (c == open) {
                    depth++;
                    if (depth > 1) accum.append(c);
                } else if (c == close) {
                    depth--;
                    if (depth > 0) accum.append(c);
                } else {
                    accum.append(c);
                }
            }
            prev = c;
        } while (depth > 0);

        String out = StringUtil.releaseBuilder(accum);
        if (depth > 0) {
            reader.rewindToMark();
            Validate.fail("Did not find balanced marker at '" + out + "'");
        }
        return out;
    }