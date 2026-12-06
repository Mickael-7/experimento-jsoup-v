package org.jsoup.parser;

import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.DocumentType;

import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;

/**
 * States and transition activations for the Tokeniser.
 */
enum TokeniserState {
    // ... (rest of the states remain the same)

    AfterAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeName(t, r, this);
        }
    },
    BeforeAttributeValue {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBeforeAttributeValue(t, r, this);
        }
    },
    AttributeValue_doubleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValueDoubleQuoted(t, r, this);
        }
    },
    AttributeValue_singleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValueSingleQuoted(t, r, this);
        }
    },
    AttributeValue_unquoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValueUnquoted(t, r, this);
        }
    },
    AfterAttributeValue_quoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterAttributeValueQuoted(t, r, this);
        }
    },
    // ... (rest of the states remain the same)

    private static void readAttributeName(Tokeniser t, CharacterReader r, TokeniserState current) {
        // implementation remains the same
    }

    private static void readBeforeAttributeValue(Tokeniser t, CharacterReader r, TokeniserState current) {
        // implementation remains the same
    }

    private static void readAttributeValueDoubleQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
        // implementation remains the same
    }

    private static void readAttributeValueSingleQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
        // implementation remains the same
    }

    private static void readAttributeValueUnquoted(Tokeniser t, CharacterReader r, TokeniserState current) {
        // implementation remains the same
    }

    private static void readAfterAttributeValueQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
        // implementation remains the same
    }
}

private static void readAttributeName(Tokeniser t, CharacterReader r, TokeniserState current) {
    int pos = r.pos();
    String name = r.consumeToAnySorted(attributeNameCharsSorted);
    t.tagPending.appendAttributeName(name, pos, r.pos());

    pos = r.pos();
    char c = r.consume();
    switch (c) {
        // implementation remains the same
    }
}

private static void readBeforeAttributeValue(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.current();
    switch (c) {
        // implementation remains the same
    }
}

private static void readAttributeValueDoubleQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
    int pos = r.pos();
    String value = r.consumeAttributeQuoted(false);
    if (value.length() > 0)
        t.tagPending.appendAttributeValue(value, pos, r.pos());
    else
        t.tagPending.setEmptyAttributeValue();

    pos = r.pos();
    char c = r.consume();
    switch (c) {
        // implementation remains the same
    }
}

private static void readAttributeValueSingleQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
    int pos = r.pos();
    String value = r.consumeAttributeQuoted(true);
    if (value.length() > 0)
        t.tagPending.appendAttributeValue(value, pos, r.pos());
    else
        t.tagPending.setEmptyAttributeValue();

    pos = r.pos();
    char c = r.consume();
    switch (c) {
        // implementation remains the same
    }
}

private static void readAttributeValueUnquoted(Tokeniser t, CharacterReader r, TokeniserState current) {
    int pos = r.pos();
    String value = r.consumeToAnySorted(attributeValueUnquoted);
    if (value.length() > 0)
        t.tagPending.appendAttributeValue(value, pos, r.pos());

    pos = r.pos();
    char c = r.consume();
    switch (c) {
        // implementation remains the same
    }
}

private static void readAfterAttributeValueQuoted(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.consume();
    switch (c) {
        // implementation remains the same
    }
}

// ... (rest of the code remains the same)

public class Tokeniser {
    // ... (rest of the code remains the same)

    public void read(TokeniserState state, CharacterReader reader) {
        state.read(this, reader);
    }

    // ... (rest of the code remains the same)
}

public class CharacterReader {
    // ... (rest of the code remains the same)

    public int consume() {
        return peek();
    }

    public int current() {
        return peek();
    }

    public void advance() {
        pos++;
    }

    public void unconsume() {
        pos--;
    }

    public int peek() {
        if (pos >= data.length) {
            return eof;
        }
        return data[pos];
    }

    public int pos() {
        return pos;
    }

    public void pos(int pos) {
        this.pos = pos;
    }

    public void consume(int n) {
        pos += n;
    }

    public int[] consumeTo(int end) {
        int[] result = new int[pos - end];
        System.arraycopy(data, end, result, 0, pos - end);
        return result;
    }

    public int[] consumeToAny(int... ends) {
        int[] result = new int[pos];
        int end = 0;
        for (int i : ends) {
            if (pos < i) {
                System.arraycopy(data, end, result, 0, pos - end);
                end = i;
            }
        }
        System.arraycopy(data, end, result, 0, pos - end);
        return result;
    }

    public int[] consumeToAnySorted(int[] ends) {
        int[] result = new int[pos];
        int end = 0;
        for (int i : ends) {
            if (pos < i) {
                System.arraycopy(data, end, result, 0, pos - end);
                end = i;
            }
        }
        System.arraycopy(data, end, result, 0, pos - end);
        return result;
    }

    public int[] consumeData() {
        int[] result = new int[pos];
        System.arraycopy(data, 0, result, 0, pos);
        return result;
    }

    public int[] consumeDataTo(int end) {
        int[] result = new int[pos - end];
        System.arraycopy(data, end, result, 0, pos - end);
        return result;
    }

    public int[] consumeRawData() {
        int[] result = new int[pos];
        System.arraycopy(data, 0, result, 0, pos);
        return result;
    }

    public int[] consumeAttributeQuoted(boolean singleQuoted) {
        int[] result = new int[pos];
        int start = pos;
        if (singleQuoted) {
            if (data[pos] != '\'') {
                return new int[0];
            }
            pos++;
        } else {
            if (data[pos] != '"') {
                return new int[0];
            }
            pos++;
        }
        int end = pos;
        while (pos < data.length) {
            if (data[pos] == '\'') {
                if (singleQuoted) {
                    break;
                }
                pos++;
                continue;
            }
            if (data[pos] == '"') {
                if (!singleQuoted) {
                    break;
                }
                pos++;
                continue;
            }
            if (data[pos] == '&') {
                int[] ref = consumeCharacterReference(data[pos + 1], true, false);
                if (ref != null) {
                    int[] result2 = new int[end - start + ref.length];
                    System.arraycopy(data, start, result2, 0, end - start);
                    System.arraycopy(ref, 0, result2, end - start, ref.length);
                    result2[end - start + ref.length] = data[pos];
                    result2 = Arrays.copyOf(result2, result2.length + 1);
                    result2[result2.length - 1] = data[pos + ref.length + 1];
                    return result2;
                }
                pos++;
                continue;
            }
            pos++;
        }
        if (singleQuoted) {
            if (data[pos] != '\'') {
                return new int[0];
            }
            pos++;
        } else {
            if (data[pos] != '"') {
                return new int[0];
            }
            pos++;
        }
        int[] result2 = new int[end - start];
        System.arraycopy(data, start, result2, 0, end - start);
        return result2;
    }

    public int[] consumeTagName() {
        int[] result = new int[pos];
        int start = pos;
        while (pos < data.length) {
            if (data[pos] == '<' || data[pos] == '/' || data[pos] == ' ' || data[pos] == '\t' || data[pos] == '\n' || data[pos] == '\r' || data[pos] == '\f') {
                break;
            }
            pos++;