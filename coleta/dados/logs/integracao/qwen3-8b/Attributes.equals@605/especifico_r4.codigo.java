package org.jsoup.nodes;

import org.jsoup.helper.Validate;
import org.jsoup.internal.QuietAppendable;
import org.jsoup.internal.SharedConstants;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Document.OutputSettings.Syntax;
import org.jsoup.parser.ParseSettings;
import org.jspecify.annotations.Nullable;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;
import static org.jsoup.nodes.Range.AttributeRange.UntrackedAttr;

public class Attributes implements Iterable<Attribute>, Cloneable {
    // The Attributes object is only created on the first use of an attribute; the Element will just have a null
    // Attribute slot otherwise

    static final char InternalPrefix = '/'; // Indicates an internal key. Can't be set via HTML. (It could be set via accessor, but not too worried about that. Suppressed from list, iter, size.)
    protected static final String dataPrefix = "data-"; // data attributes
    private static final String EmptyString = "";

    // manages the key/val arrays
    private static final int InitialCapacity = 3; // sampling found mean count when attrs present = 1.49; 1.08 overall. 2.6:1 don't have any attrs.
    private static final int GrowthFactor = 2;
    static final int NotFound = -1;

    // the number of instance fields is kept as low as possible giving an object size of 24 bytes
    int size = 0; // number of slots used (not total capacity, which is keys.length). Package visible for actual size (incl internal)
    @Nullable String[] keys = new String[InitialCapacity]; // keys is not null, but contents may be. Same for vals
    @Nullable Object[] vals = new Object[InitialCapacity]; // Genericish: all non-internal attribute values must be Strings and are cast on access.
    // todo - make keys iterable without creating Attribute objects

    // check there's room for more
    private void checkCapacity(int minNewSize) {
        Validate.isTrue(minNewSize >= size);
        int curCap = keys.length;
        if (curCap >= minNewSize)
            return;
        int newCap = curCap >= InitialCapacity ? size * GrowthFactor : InitialCapacity;
        if (minNewSize > newCap)
            newCap = minNewSize;

        keys = Arrays.copyOf(keys, newCap);
        vals = Arrays.copyOf(vals, newCap);
    }

    int indexOfKey(String key) {
        Validate.notNull(key);
        for (int i = 0; i < size; i++) {
            if (key.equals(keys[i]))
                return i;
        }
        return NotFound;
    }

    int visibleIndexOfKey(String key) {
        Validate.notNull(key);
        int visible = 0;
        for (int i = 0; i < size; i++) {
            String attrKey = keys[i];
            if (isInternalKey(attrKey))
                continue;
            if (key.equals(attrKey))
                return visible;
            visible++;
        }
        return NotFound;
    }

    private int visibleIndex(int index) {
        int visible = 0;
        for (int i = 0; i < index; i++) {
            if (!isInternalKey(keys[i]))
                visible++;
        }
        return visible;
    }

    private int indexOfKeyIgnoreCase(String key) {
        Validate.notNull(key);
        for (int i = 0; i < size; i++) {
            if (equalsIgnoreAsciiCase(key, keys[i]))
                return i;
        }
        return NotFound;
    }

    static String checkNotNull(@Nullable Object val) {
        return val instanceof String ? (String) val : EmptyString;
    }

    public String get(String key) {
        int i = indexOfKey(key);
        return i == NotFound ? EmptyString : checkNotNull(vals[i]);
    }

    @Nullable public Attribute attribute(String key) {
        int i = indexOfKey(key);
        return i == NotFound ? null : new Attribute(key, checkNotNull(vals[i]), this);
    }

    public String getIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        return i == NotFound ? EmptyString : checkNotNull(vals[i]);
    }

    public Attributes add(String key, @Nullable String value) {
        addObject(key, value);
        return this;
    }

    private void addObject(String key, @Nullable Object value) {
        checkCapacity(size + 1);
        keys[size] = key;
        vals[size] = value;
        size++;
    }

    public Attributes put(String key, @Nullable String value) {
        Validate.notNull(key);
        int i = indexOfKey(key);
        if (i != NotFound)
            vals[i] = value;
        else
            addObject(key, value);
        return this;
    }

    Map<String, Object> userData() {
        final Map<String, Object> userData;
        int i = indexOfKey(SharedConstants.UserDataKey);
        if (i == NotFound) {
            userData = new HashMap<>();
            addObject(SharedConstants.UserDataKey, userData);
        } else {
            userData = (Map<String, Object>) vals[i];
        }
        assert userData != null;
        return userData;
    }

    boolean hasUserData() {
        return hasKey(SharedConstants.UserDataKey);
    }

    @Nullable public Object userData(String key) {
        Validate.notNull(key);
        if (!hasUserData()) return null;
        Map<String, Object> userData = userData();
        return userData.get(key);
    }

    public Attributes userData(String key, @Nullable Object value) {
        Validate.notNull(key);
        if (value == null && !hasKey(SharedConstants.UserDataKey)) return this;
        Map<String, Object> userData = userData();
        if (value == null) userData.remove(key);
        else userData.put(key, value);
        return this;
    }

    @Nullable Range.Spans spans() {
        int i = indexOfKey(SharedConstants.RangeSpansKey);
        return i == NotFound ? null : (Range.Spans) vals[i];
    }

    Range.Spans ensureSpans() {
        Range.Spans rangeSpans = spans();
        if (rangeSpans == null) {
            rangeSpans = new Range.Spans();
            addObject(SharedConstants.RangeSpansKey, rangeSpans);
        }
        return rangeSpans;
    }

    void putSpans(Range.Spans rangeSpans) {
        int i = indexOfKey(SharedConstants.RangeSpansKey);
        if (i == NotFound) {
            addObject(SharedConstants.RangeSpansKey, rangeSpans);
        } else {
            Range.Spans attributeSpans = (Range.Spans) vals[i];
            rangeSpans.copyAttributeRanges(attributeSpans);
            vals[i] = rangeSpans;
        }
    }

    void putIgnoreCase(String key, @Nullable String value) {
        int i = indexOfKeyIgnoreCase(key);
        if (i != NotFound) {
            vals[i] = value;
            String old = keys[i];
            assert old != null;
            if (!old.equals(key))
                keys[i] = key;
        } else
            addObject(key, value);
    }

    public Attributes put(String key, boolean value) {
        if (value)
            putIgnoreCase(key, null);
        else
            remove(key);
        return this;
    }

    public Attributes put(Attribute attribute) {
        Validate.notNull(attribute);
        put(attribute.getKey(), attribute.getValue());
        attribute.parent = this;
        return this;
    }

    private void remove(int index) {
        Validate.isFalse(index >= size);
        Range.Spans rangeSpans = spans();
        if (rangeSpans != null && !isInternalKey(keys[index]))
            rangeSpans.removeAttributeRange(visibleIndex(index));

        int shifted = size - index - 1;
        if (shifted > 0) {
            System.arraycopy(keys, index + 1, keys, index, shifted);
            System.arraycopy(vals, index + 1, vals, index, shifted);
        }
        size--;
        keys[size] = null;
        vals[size] = null;
    }

    public void remove(String key) {
        int i = indexOfKey(key);
        if (i != NotFound)
            remove(i);
    }

    public void removeIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        if (i != NotFound)
            remove(i);
    }

    public boolean hasKey(String key) {
        return indexOfKey(key) != NotFound;
    }

    public boolean hasKeyIgnoreCase(String key) {
        return indexOfKeyIgnoreCase(key) != NotFound;
    }

    public boolean hasDeclaredValueForKey(String key) {
        int i = indexOfKey(key);
        return i != NotFound && vals[i] != null;
    }

    public boolean hasDeclaredValueForKeyIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        return i != NotFound && vals[i] != null;
    }

    public int size() {
        if (size == 0) return 0;
        int count = 0;
        for (int i = 0; i < size; i++) {
            if (!isInternalKey(keys[i]))
                count++;
        }
        return count;
    }

    public boolean isEmpty() {
        return size() == 0;
    }

    public void addAll(Attributes incoming) {
        int incomingSize = incoming.size