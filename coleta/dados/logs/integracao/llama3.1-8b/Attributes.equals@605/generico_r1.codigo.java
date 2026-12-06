@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;
    if (size() != that.size()) return false;

    int[] indexes = new int[size];
    for (int i = 0; i < size; i++) {
        String key = keys[i];
        assert key != null;
        if (isInternalKey(key)) continue;

        indexes[i] = indexOfKeyIgnoreCase(key);
    }

    for (int i = 0; i < size; i++) {
        if (keysEqual(keys[i], keys[indexes[i]], true)) continue;
        return false;
    }

    return true;
}