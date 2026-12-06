@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;
    if (size() != that.size()) return false;
    Map<String, Integer> thisMap = new HashMap<>();
    for (int i = 0; i < size; i++) {
        String key = keys[i];
        assert key != null;
        if (isInternalKey(key)) continue;

        thisMap.put(key, i);
    }
    for (int i = 0; i < that.size; i++) {
        String key = that.keys[i];
        assert key != null;
        if (isInternalKey(key)) continue;

        Integer index = thisMap.get(key);
        if (index == null || !Objects.equals(vals[index], that.vals[i])) return false;
    }
    return true;
}