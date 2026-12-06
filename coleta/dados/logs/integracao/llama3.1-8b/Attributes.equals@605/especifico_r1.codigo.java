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

    private boolean hasKey(String key) {
        return indexOfKey(key) != NotFound;
    }

    private boolean hasKeyIgnoreCase(String key) {
        return indexOfKeyIgnoreCase(key) != NotFound;
    }

    /**
     Get an attribute value by key.
     @param key the (case-sensitive) attribute key
     @return the attribute value if set; or empty string if not set (or a boolean attribute).
     @see #hasKey(String)
     */
    public String get(String key) {
        int i = indexOfKey(key);
        return i == NotFound ? EmptyString : checkNotNull(vals[i]);
    }

    /**
     Get an Attribute by key. The Attribute will remain connected to these Attributes, so changes made via
     {@link Attribute#setKey(String)}, {@link Attribute#setValue(String)} etc will cascade back to these Attributes and
     their owning Element.
     @param key the (case-sensitive) attribute key
     @return the Attribute for this key, or null if not present.
     @since 1.17.2
     */
    @Nullable public Attribute attribute(String key) {
        int i = indexOfKey(key);
        return i == NotFound ? null : new Attribute(key, checkNotNull(vals[i]), this);
    }

    /**
     * Get an attribute's value by case-insensitive key
     * @param key the attribute name
     * @return the first matching attribute value if set; or empty string if not set (ora boolean attribute).
     */
    public String getIgnoreCase(String key) {
        int i = indexOfKeyIgnoreCase(key);
        return i == NotFound ? EmptyString : checkNotNull(vals[i]);
    }

    /**
     * Adds a new attribute. Will produce duplicates if the key already exists.
     * @see Attributes#put(String, String)
     */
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

    /**
     * Set a new attribute, or replace an existing one by key.
     * @param key case sensitive attribute key (not null)
     * @param value attribute value (which can be null, to set a true boolean attribute)
     * @return these attributes, for chaining
     */
    public Attributes put(String key, @Nullable String value) {
        Validate.notNull(key);
        int i = indexOfKey(key);
        if (i != NotFound)
            vals[i] = value;
        else
            addObject(key, value);
        return this;
    }

    // ...

    private int indexOfKey(String key) {
        Validate.notNull(key);
        for (int i = 0; i < size; i++) {
            if (key.equals(keys[i]))
                return i;
        }
        return NotFound;
    }

    // ...

    public boolean areKeysEqual(int i, int j) {
        return keys[i].equals(keys[j]);
    }

    public boolean areValuesEqual(int i, int j) {
        return Objects.equals(vals[i], vals[j]);
    }

    public boolean isDuplicate(int i, int j) {
        return areKeysEqual(i, j) && areValuesEqual(i, j);
    }

    public boolean areDuplicates(int i, int j) {
        return i < j && isDuplicate(i, j);
    }

    public int countDuplicates() {
        int count = 0;
        for (int i = 0; i < size; i++) {
            for (int j = i + 1; j < size; j++) {
                if (isDuplicate(i, j))
                    count++;
            }
        }
        return count;
    }

    public int countDuplicates(int i) {
        int count = 0;
        for (int j = i + 1; j < size; j++) {
            if (isDuplicate(i, j))
                count++;
        }
        return count;
    }

    public int countDuplicatesIgnoringCase() {
        int count = 0;
        for (int i = 0; i < size; i++) {
            for (int j = i + 1; j < size; j++) {
                if (keysEqual(keys[i], keys[j], false))
                    count++;
            }
        }
        return count;
    }

    public int countDuplicatesIgnoringCase(int i) {
        int count = 0;
        for (int j = i + 1; j < size; j++) {
            if (keysEqual(keys[i], keys[j], false))
                count++;
        }
        return count;
    }

    private boolean keysEqual(String first, String second, boolean caseSensitive) {
        return caseSensitive ? first.equals(second) : equalsIgnoreAsciiCase(first, second);
    }

    public boolean containsDuplicateKey(String key) {
        for (int i = 0; i < size; i++) {
            if (key.equals(keys[i]))
                return true;
        }
        return false;
    }

    public boolean containsDuplicateKeyIgnoreCase(String key) {
        for (int i = 0; i < size; i++) {
            if (equalsIgnoreAsciiCase(key, keys[i]))
                return true;
        }
        return false;
    }

    public int countDuplicateKeys(String key) {
        int count = 0;
        for (int i = 0; i < size; i++) {
            if (key.equals(keys[i]))
                count++;
        }
        return count;
    }

    public int countDuplicateKeysIgnoreCase(String key) {
        int count = 0;
        for (int i = 0; i < size; i++) {
            if (equalsIgnoreAsciiCase(key, keys[i]))
                count++;
        }
        return count;
    }

    public void removeDuplicates() {
        int newCapacity = 0;
        for (int i = 0; i < size; i++) {
            boolean isDuplicate = false;
            for (int j = 0; j < i; j++) {
                if (isDuplicate(i, j)) {
                    isDuplicate = true;
                    break;
                }
            }
            if (!isDuplicate) {
                newCapacity++;
            }
        }
        keys = Arrays.copyOf(keys, newCapacity);
        vals = Arrays.copyOf(vals, newCapacity);
        size = newCapacity;
    }

    public void removeDuplicatesIgnoringCase() {
        int newCapacity = 0;
        for (int i = 0; i < size; i++) {
            boolean isDuplicate = false;
            for (int j = 0; j < i; j++) {
                if (keysEqual(keys[i], keys[j], false)) {
                    isDuplicate = true;
                    break;
                }
            }
            if (!isDuplicate) {
                newCapacity++;
            }
        }
        keys = Arrays.copyOf(keys, newCapacity);
        vals = Arrays.copyOf(vals, newCapacity);
        size = newCapacity;
    }

    public void removeDuplicatesWithKey(String key) {
        int newCapacity = 0;
        for (int i = 0; i < size; i++) {
            if (!key.equals(keys[i])) {
                newCapacity++;
            }
        }
        keys = Arrays.copyOf(keys, newCapacity);
        vals = Arrays.copyOf(vals, newCapacity);
        size = newCapacity;
    }

    public void removeDuplicatesWithKeyIgnoreCase(String key) {
        int newCapacity = 0;
        for (int i = 0; i < size; i++) {
            if (!equalsIgnoreAsciiCase(key, keys[i])) {
                newCapacity++;
            }
        }
        keys = Arrays.copyOf(keys, newCapacity);
        vals = Arrays.copyOf(vals, newCapacity);
        size = newCapacity;
    }

    // ...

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

    public void removeDuplicatesUsingEquals() {
        int newCapacity = 0;
        for (int i = 0; i < size; i++) {
            boolean isDuplicate = false;
            for (int j = 0; j < i; j++) {
                if (