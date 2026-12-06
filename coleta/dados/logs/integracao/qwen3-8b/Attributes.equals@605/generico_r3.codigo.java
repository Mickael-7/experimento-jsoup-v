@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;
    if (size() != that.size()) return false;

    for (int i = 0; i < size; i++) {
        String key = keys[i];
        if (isInternalKey(key)) continue;

        String keyHere = key;
        String keyThere = that.findVisibleKey(key);

        if (keyThere == null) return false;

        if (!Objects.equals(vals[i], that.findValue(keyThere))) {
            return false;
        }
    }

    return true;
}

private String findVisibleKey(String key) {
    for (int i = 0; i < that.size; i++) {
        String thatKey = that.keys[i];
        if (thatKey == null) continue;
        if (!that.isInternalKey(thatKey) && key.equals(thatKey)) {
            return thatKey;
        }
    }
    return null;
}

private Object findValue(String key) {
    for (int i = 0; i < that.size; i++) {
        String thatKey = that.keys[i];
        if (thatKey == null) continue;
        if (!that.isInternalKey(thatKey) && key.equals(thatKey)) {
            return that.vals[i];
        }
    }
    return null;
}