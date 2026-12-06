@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;
    if (size() != that.size()) return false;

    Map<String, String> thisMap = new HashMap<>();
    for (int i = 0; i < size; i++) {
        String key = keys[i];
        assert key != null;
        if (isInternalKey(key)) continue;

        thisMap.put(key, vals[i] != null ? (String) vals[i] : "");
    }

    Map<String, String> thatMap = new HashMap<>();
    for (int i = 0; i < that.size; i++) {
        String key = that.keys[i];
        assert key != null;
        if (isInternalKey(key)) continue;

        thatMap.put(key, that.vals[i] != null ? (String) that.vals[i] : "");
    }

    return thisMap.equals(thatMap);
}