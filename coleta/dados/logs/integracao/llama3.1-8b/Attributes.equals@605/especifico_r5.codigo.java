public class Attributes implements Iterable<Attribute>, Cloneable {

    // ...

    private int indexOfKey(String key) {
        Validate.notNull(key);
        for (int i = 0; i < size; i++) {
            if (key.equals(keys[i]))
                return i;
        }
        return NotFound;
    }

    private int indexOfKeyIgnoreCase(String key) {
        Validate.notNull(key);
        for (int i = 0; i < size; i++) {
            if (equalsIgnoreAsciiCase(key, keys[i]))
                return i;
        }
        return NotFound;
    }

    private void put(String key, @Nullable String value) {
        Validate.notNull(key);
        int i = indexOfKey(key);
        if (i != NotFound)
            vals[i] = value;
        else
            addObject(key, value);
    }

    // ...

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Attributes that = (Attributes) o;
        if (size() != that.size()) return false;
        return areAttributesEqual(this, that);
    }

    private boolean areAttributesEqual(Attributes thisAttributes, Attributes thatAttributes) {
        for (int i = 0; i < thisAttributes.size(); i++) {
            String key = thisAttributes.keys[i];
            assert key != null;
            if (isInternalKey(key)) continue;

            int here = 0, there = 0;
            for (int j = 0; j < thisAttributes.size(); j++) {
                if (key.equals(thisAttributes.keys[j]) && Objects.equals(thisAttributes.vals[i], thisAttributes.vals[j])) here++;
            }
            for (int j = 0; j < thatAttributes.size; j++) {
                if (key.equals(thatAttributes.keys[j]) && Objects.equals(thatAttributes.vals[j], thisAttributes.vals[i])) there++;
            }
            if (here != there) return false;
        }
        return true;
    }

    private int hashCode() {
        int result = 0;
        for (int i = 0; i < size; i++) {
            String key = keys[i];
            assert key != null;
            if (!isInternalKey(key))
                result += 31 * key.hashCode() + Objects.hashCode(vals[i]);
        }
        return result;
    }

    @Override
    public int hashCode() {
        return hashCode();
    }

    // ...

    private boolean hasKey(String key) {
        int i = indexOfKey(key);
        return i != NotFound;
    }

    private boolean hasKeyIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        return i != NotFound;
    }

    private boolean hasDeclaredValueForKey(String key) {
        int i = indexOfKey(key);
        return i != NotFound && vals[i] != null;
    }

    private boolean hasDeclaredValueForKeyIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        return i != NotFound && vals[i] != null;
    }

    private void remove(int index) {
        Validate.isFalse(index >= size);
        Range.Spans rangeSpans = spans();
        // Source ranges are stored by visible attribute index; internal metadata slots have no matching range record.
        if (rangeSpans != null && !isInternalKey(keys[index]))
            rangeSpans.removeAttributeRange(visibleIndex(index));

        int shifted = size - index - 1;
        if (shifted > 0) {
            System.arraycopy(keys, index + 1, keys, index, shifted);
            System.arraycopy(vals, index + 1, vals, index, shifted);
        }
        size--;
        keys[size] = null; // release hold
        vals[size] = null;
    }

    private void remove(String key) {
        int i = indexOfKey(key);
        if (i != NotFound)
            remove(i);
    }

    private void removeIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        if (i != NotFound)
            remove(i);
    }

    private void add(String key, @Nullable String value) {
        addObject(key, value);
    }

    private void addObject(String key, @Nullable Object value) {
        checkCapacity(size + 1);
        keys[size] = key;
        vals[size] = value;
        size++;
    }

    private void putIgnoreCase(String key, @Nullable String value) {
        int i = indexOfKeyIgnoreCase(key);
        if (i != NotFound) {
            vals[i] = value;
            String old = keys[i];
            assert old != null;
            if (!old.equals(key)) // case changed, update
                keys[i] = key;
        }
        else
            addObject(key, value);
    }

    private void put(String key, boolean value) {
        if (value)
            putIgnoreCase(key, null);
        else
            remove(key);
    }

    private void put(Attribute attribute) {
        Validate.notNull(attribute);
        put(attribute.getKey(), attribute.getValue());
        attribute.parent = this;
    }

    private void put(String key, @Nullable String value) {
        Validate.notNull(key);
        int i = indexOfKey(key);
        if (i != NotFound)
            vals[i] = value;
        else
            addObject(key, value);
    }

    private void putIgnoreCase(String key, @Nullable String value) {
        int i = indexOfKeyIgnoreCase(key);
        if (i != NotFound) {
            vals[i] = value;
            String old = keys[i];
            assert old != null;
            if (!old.equals(key)) // case changed, update
                keys[i] = key;
        }
        else
            addObject(key, value);
    }

    private void addAll(Attributes incoming) {
        int incomingSize = incoming.size(); // not adding internal
        if (incomingSize == 0) return;
        checkCapacity(size + incomingSize);

        boolean needsPut = size != 0; // if this set is empty, no need to check existing set, so can add() vs put()
        // (and save bashing on the indexOfKey()
        for (Attribute attr : incoming) {
            if (needsPut)
                put(attr);
            else
                addObject(attr.getKey(), attr.getValue());
        }
    }

    private void normalize() {
        for (int i = 0; i < size; i++) {
            assert keys[i] != null;
            String key = keys[i];
            assert key != null;
            if (!isInternalKey(key))
                keys[i] = asciiLowerCase(key);
        }
    }

    private int deduplicate(ParseSettings settings) {
        if (size == 0) return 0;
        boolean preserve = settings.preserveAttributeCase();
        int dupes = 0;
        for (int i = 0; i < size; i++) {
            String keyI = keys[i];
            assert keyI != null;
            for (int j = i + 1; j < size; j++) {
                if (keysEqual(keyI, keys[j], preserve)) {
                    dupes++;
                    remove(j);
                    j--;
                }
            }
        }
        return dupes;
    }

    private static class Dataset extends AbstractMap<String, String> {

        // ...

        private class EntrySet extends AbstractSet<Map.Entry<String, String>> {

            // ...

            private class DatasetIterator implements Iterator<Map.Entry<String, String>> {

                // ...

                @Override
                public Entry<String, String> next() {
                    return new Attribute(attr.getKey().substring(dataPrefix.length()), attr.getValue());
                }

                @Override
                public void remove() {
                    attributes.remove(attr.getKey());
                }
            }
        }
    }
}

private boolean keysEqual(String first, String second, boolean caseSensitive) {
    return caseSensitive ? first.equals(second) : equalsIgnoreAsciiCase(first, second);
}

private int visibleIndex(int index) {
    int visible = 0;
    for (int i = 0; i < index; i++) {
        if (!isInternalKey(keys[i]))
            visible++;
    }
    return visible;
}

private int visibleIndexOfKey(String key) {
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

@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;
    if (size() != that.size()) return false;
    return areAttributesEqual(this, that);
}

private boolean areAttributesEqual(Attributes thisAttributes, Attributes thatAttributes) {
    for (int i = 0; i < thisAttributes.size(); i++) {
        String key = thisAttributes.keys[i];
        assert key != null;
        if (isInternalKey(key)) continue;

        int here = 0, there = 0;
        for (int j = 0; j < thisAttributes.size(); j++) {
            if (key.equals(thisAttributes.keys[j]) && Objects.equals(thisAttributes.vals[i], thisAttributes.vals[j])) here++;
        }
        for (int j = 0; j < thatAttributes.size; j++) {
            if (key.equals(thatAttributes.keys[j]) && Objects.equals(thatAttributes.vals[j], thisAttributes.vals[i])) there++;
        }
        if (here != there) return false;
    }
    return true