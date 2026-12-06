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

        String value = get(key);
        String thatValue = that.get(key);
        if (!value.equals(thatValue)) {
            return false;
        }
    }

    return true;
}