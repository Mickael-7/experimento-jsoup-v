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

    /**
     * Checks if these attributes contain an attribute with this key.
     * @param key key to check for
     * @return true if key exists, false otherwise
     */
    public boolean hasKeyIgnoreCase(String key) {
        return indexOfKeyIgnoreCase(key) != NotFound;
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

    // ...

    private boolean hasKeyIgnoreCaseCaseSensitive(String key) {
        int i = indexOfKeyIgnoreCase(key);
        return i != NotFound && isKeyCaseSensitive(i);
    }

    private boolean isKeyCaseSensitive(int index) {
        return keys[index].length() > 1 && keys[index].charAt(0) == InternalPrefix;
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
        // Check for case insensitive keys
        for (int i = 0; i < size; i++) {
            String key = keys[i];
            assert key != null;
            if (isInternalKey(key)) continue;

            int here = 0, there = 0;
            for (int j = 0; j < size; j++) {
                if (hasKeyIgnoreCaseCaseSensitive(key) && key.equals(keys[j]) && Objects.equals(vals[i], vals[j])) here++;
            }
            for (int j = 0; j < that.size; j++) {
                if (hasKeyIgnoreCaseCaseSensitive(key) && key.equals(that.keys[j]) && Objects.equals(vals[i], that.vals[j])) there++;
            }
            if (here != there) return false;
        }
        return true;
    }
}

private boolean hasKey(String key) {
    int i = indexOfKey(key);
    return i != NotFound && !isKeyCaseSensitive(i);
}

private int indexOfKeyCaseSensitive(String key) {
    Validate.notNull(key);
    for (int i = 0; i < size; i++) {
        if (keys[i].equals(key))
            return i;
    }
    return NotFound;
}

private boolean isKeyCaseSensitive(int index) {
    return keys[index].length() > 1 && keys[index].charAt(0) == InternalPrefix;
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
    // Check for case sensitive keys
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
    // Check for case insensitive keys
    for (int i = 0; i < size; i++) {
        String key = keys[i];
        assert key != null;
        if (isInternalKey(key)) continue;

        int here = 0, there = 0;
        for (int j = 0; j < size; j++) {
            if (hasKeyIgnoreCase(key) && key.equals(keys[j]) && Objects.equals(vals[i], vals[j])) here++;
        }
        for (int j = 0; j < that.size; j++) {
            if (hasKeyIgnoreCase(key) && key.equals(that.keys[j]) && Objects.equals(vals[i], that.vals[j])) there++;
        }
        if (here != there) return false;
    }
    return true;
}

public class Attribute {
    // ...

    public boolean isDataAttribute() {
        return key.startsWith(dataPrefix);
    }

    // ...
}

@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;

    // Check for case sensitive keys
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
    // Check for case insensitive keys
    for (int i = 0; i < size; i++) {
        String key = keys[i];
        assert key != null;
        if (isInternalKey(key)) continue;

        int here = 0, there = 0;
        for (int j = 0; j < size; j++) {
            if (hasKeyIgnoreCase(key) && key.equals(keys[j]) && Objects.equals(vals[i], vals[j])) here++;
        }
        for (int j = 0; j < that.size; j++) {
            if (hasKeyIgnoreCase(key) && key.equals(that.keys[j]) && Objects.equals(vals[i], that.vals[j])) there++;
        }
        if (here != there) return false;
    }
    return true;
}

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

    /**
     * Checks if these attributes contain an attribute with this key.
     * @param key key to check for
     * @return true if key exists, false otherwise
     */
    public boolean hasKeyIgnoreCase(String key) {
        return indexOfKeyIgnoreCase(key) != NotFound;
    }

    // ...

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Attributes that = (Attributes) o;

        // Check for case sensitive keys
        for (int i = 0; i < size; i++) {
            String key = keys[i];
            assert key !=