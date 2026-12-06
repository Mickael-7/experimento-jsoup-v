/**
 * Consume the remainder of a group whose opening delimiter has already been consumed. The closing delimiter is
 * consumed but excluded from the result. Quotes and escapes follow {@link #chompBalanced(char, char)}.
 * If the group is unbalanced, restore the queue position.
 * 
 * @param open opener
 * @param close closer
 * @return remaining group contents, excluding the closing delimiter
 * @throws IllegalArgumentException if the group is unbalanced
 */
public String chompBalancedRemainder(char open, char close) {
    return chompBalanced(open, close, 1);
}

/**
 * Pulls a balanced string off the queue. E.g. if queue is "(one (two) three) four", (,) will return "one (two) three",
 * and leave " four" on the queue. Unbalanced openers and closers can be quoted (with ' or ") or escaped (with \).
 * Those escapes will be left in the returned string, which is suitable for regexes (where we need to preserve the
 * escape), but unsuitable for contains text strings; use unescape for that.
 * 
 * @param open opener
 * @param close closer
 * @param depth the current depth, used to determine when the group is balanced
 * @return data matched from the queue
 */
private String chompBalanced(char open, char close, int depth) {
    StringBuilder accum = StringUtil.borrowBuilder();
    char prev = 0;
    boolean inSingle = false;
    boolean inDouble = false;
    boolean inRegexQE = false; // regex \Q .. \E escapes from Pattern.quote()
    reader.mark(); // mark the initial position to restore if needed

    do {
        if (isEmpty()) break;
        char c = consume();
        if (prev == Esc) {
            if      (c == 'Q') inRegexQE = true;
            else if (c == 'E') inRegexQE = false;
            accum.append(c);
        } else {
            if      (c == '\'' && c != open && !inDouble) inSingle = !inSingle;
            else if (c == '"'  && c != open && !inSingle) inDouble = !inDouble;

            if (inSingle || inDouble || inRegexQE) {
                accum.append(c);
            } else if (c == open) {
                depth++;
                if (depth > 1) accum.append(c); // don't include the outer match pair in the return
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
    if (depth > 0) {// ran out of queue before seeing enough )
        reader.rewindToMark(); // restore position if we don't have a balanced string
        Validate.fail("Did not find balanced marker at '" + out + "'");
    }
    return out;
}

/**
 * Consume a balanced group from the queue.
 * 
 * @param open opener
 * @param close closer
 * @return the balanced group
 */
public String chompBalanced(char open, char close) {
    return chompBalanced(open, close, 0);
}

/**
 * Consumes a string from the queue, up to but not including the first occurrence of the specified sequence.
 * 
 * @param seq the sequence to consume
 * @return the consumed string
 */
public String consumeUpTo(String seq) {
    return reader.consumeUpTo(seq);
}