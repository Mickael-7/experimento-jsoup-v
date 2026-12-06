@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;
    if (size() != that.size()) return false;

    for (int i = 0; i < size; i++) {
        String key = keys[i];
        if (isInternalKey(key)) continue;

        if (!hasKeyIgnoreCase(key)) {
            return false;
        }

        if (!keyEqualsIgnoreCase(key, that, key)) {
            return false;
        }
    }

    return true;
}

private boolean keyEqualsIgnoreCase(String key, Attributes that, String thatKey) {
    int i = indexOfKeyIgnoreCase(key);
    int j = that.indexOfKeyIgnoreCase(thatKey);
    return Objects.equals(vals[i], that.vals[j]);
}