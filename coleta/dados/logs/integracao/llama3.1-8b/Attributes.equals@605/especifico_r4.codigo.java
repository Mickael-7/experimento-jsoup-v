public class Attributes implements Iterable<Attribute>, Cloneable {
    // ...

    private int indexOfKeyIgnoreCase(String key) {
        Validate.notNull(key);
        for (int i = 0; i < size; i++) {
            if (equalsIgnoreAsciiCase(key, keys[i]))
                return i;
        }
        return NotFound;
    }

    private int indexOfKeyWithCase(String key) {
        Validate.notNull(key);
        for (int i = 0; i < size; i++) {
            if (key.equals(keys[i]))
                return i;
        }
        return NotFound;
    }

    private boolean hasKeyIgnoreCase(String key) {
        return indexOfKeyIgnoreCase(key) != NotFound;
    }

    private boolean hasKeyWithCase(String key) {
        return indexOfKeyWithCase(key) != NotFound;
    }

    private boolean hasDeclaredValueForKeyIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        return i != NotFound && vals[i] != null;
    }

    private boolean hasDeclaredValueForKeyWithCase(String key) {
        int i = indexOfKeyWithCase(key);
        return i != NotFound && vals[i] != null;
    }

    private int indexOfKeyWithCase(String key, boolean caseSensitive) {
        Validate.notNull(key);
        for (int i = 0; i < size; i++) {
            if (caseSensitive ? key.equals(keys[i]) : equalsIgnoreAsciiCase(key, keys[i]))
                return i;
        }
        return NotFound;
    }

    private boolean hasKeyWithCase(String key, boolean caseSensitive) {
        return indexOfKeyWithCase(key, caseSensitive) != NotFound;
    }

    private boolean hasDeclaredValueForKeyWithCase(String key, boolean caseSensitive) {
        int i = indexOfKeyWithCase(key, caseSensitive);
        return i != NotFound && vals[i] != null;
    }

    public String getIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        return i == NotFound ? EmptyString : checkNotNull(vals[i]);
    }

    public String getWithCase(String key) {
        int i = indexOfKeyWithCase(key);
        return i == NotFound ? EmptyString : checkNotNull(vals[i]);
    }

    public boolean hasKey(String key) {
        return hasKeyWithCase(key, true);
    }

    public boolean hasKeyIgnoreCase(String key) {
        return hasKeyWithCase(key, false);
    }

    public boolean hasDeclaredValueForKey(String key) {
        return hasDeclaredValueForKeyWithCase(key, true);
    }

    public boolean hasDeclaredValueForKeyIgnoreCase(String key) {
        return hasDeclaredValueForKeyWithCase(key, false);
    }

    public void putIgnoreCase(String key, @Nullable String value) {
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

    public void putWithCase(String key, @Nullable String value) {
        int i = indexOfKeyWithCase(key, true);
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

    public Attributes add(String key, @Nullable String value) {
        addObject(key, value);
        return this;
    }

    public Attributes put(String key, @Nullable String value) {
        Validate.notNull(key);
        int i = indexOfKeyWithCase(key, true);
        if (i != NotFound)
            vals[i] = value;
        else
            addObject(key, value);
        return this;
    }

    public void remove(String key) {
        int i = indexOfKeyWithCase(key, true);
        if (i != NotFound)
            remove(i);
    }

    public void removeIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        if (i != NotFound)
            remove(i);
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Attributes that = (Attributes) o;
        if (size() != that.size()) return false;
        for (int i = 0; i < size; i++) {
            String key = keys[i];
            assert key != null;
            if (isInternalKey(key)) continue;

            int here = 0, there = 0;
            for (int j = 0; j < size; j++) {
                if (key.equals(keys[j]) && Objects.equals(vals[i], vals[j])) here++;
            }
            for (int j = 0; j < that.size; j++) {
                if (key.equals(that.keys[j]) && Objects.equals(vals[i], that.vals[j])) there++;
            }
            if (here != there) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = 0;
        for (int i = 0; i < size; i++) {
            String key = keys[i];
            assert key != null;
            if (!isInternalKey(key))
                result += 31 * key.hashCode() + Objects.hashCode(vals[i]);
        }
        return result;
    }

    private static class AttributeKeyComparator implements Comparator<String> {
        private final boolean caseSensitive;

        private AttributeKeyComparator(boolean caseSensitive) {
            this.caseSensitive = caseSensitive;
        }

        @Override
        public int compare(String o1, String o2) {
            if (caseSensitive)
                return o1.equals(o2) ? 0 : -1;
            else
                return equalsIgnoreAsciiCase(o1, o2) ? 0 : -1;
        }
    }
}

public class Attributes implements Iterable<Attribute>, Cloneable {
    // ...

    @Override
    public int hashCode() {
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
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Attributes that = (Attributes) o;
        if (size() != that.size()) return false;
        for (int i = 0; i < size; i++) {
            String key = keys[i];
            assert key != null;
            if (isInternalKey(key)) continue;

            int here = 0, there = 0;
            for (int j = 0; j < size; j++) {
                if (key.equals(keys[j]) && Objects.equals(vals[i], vals[j])) here++;
            }
            for (int j = 0; j < that.size; j++) {
                if (key.equals(that.keys[j]) && Objects.equals(vals[i], that.vals[j])) there++;
            }
            if (here != there) return false;
        }
        return true;
    }

    public boolean equalsWithCase(String key1, String key2, String value1, String value2) {
        return key1.equals(key2) && Objects.equals(value1, value2);
    }

    public boolean equalsIgnoreCase(String key1, String key2, String value1, String value2) {
        return equalsIgnoreAsciiCase(key1, key2) && Objects.equals(value1, value2);
    }

    public boolean equalsKey(String key, String value) {
        int i = indexOfKeyWithCase(key, true);
        return i != NotFound && Objects.equals(value, vals[i]);
    }

    public boolean equalsKeyIgnoreCase(String key, String value) {
        int i = indexOfKeyIgnoreCase(key);
        return i != NotFound && Objects.equals(value, vals[i]);
    }

    public boolean equalsKeyWithCase(String key, boolean caseSensitive, String value) {
        int i = indexOfKeyWithCase(key, caseSensitive);
        return i != NotFound && Objects.equals(value, vals[i]);
    }

    public boolean equalsKeyIgnoreCaseWithCase(String key, boolean caseSensitive, String value) {
        int i = indexOfKeyIgnoreCase(key);
        return i != NotFound && Objects.equals(value, vals[i]);
    }

    public boolean hasKeyWithCase(String key, boolean caseSensitive) {
        return indexOfKeyWithCase(key, caseSensitive) != NotFound;
    }

    public boolean hasKeyIgnoreCase(String key) {
        return indexOfKeyIgnoreCase(key) != NotFound;
    }

    public boolean hasKeyWithCase(String key) {
        return indexOfKeyWithCase(key, true) != NotFound;
    }

    public boolean hasKeyIgnoreCaseWithCase(String key, boolean caseSensitive) {
        return indexOfKeyIgnoreCase(key) != NotFound;
    }

    private int indexOfKeyWithCase(String key, boolean caseSensitive) {
        Validate.notNull(key);
        for (int i = 0; i < size; i++) {
            if (caseSensitive ? key.equals(keys[i]) : equalsIgnoreAsciiCase(key, keys[i]))
                return i;
        }
        return NotFound;
    }

    private boolean hasDeclaredValueForKeyWithCase(String key, boolean caseSensitive) {
        int i = indexOfKeyWithCase(key, caseSensitive);
        return i != NotFound && vals[i] != null;
    }

    private boolean hasDeclaredValueForKeyIgnoreCase(String key) {