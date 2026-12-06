@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;
    return equalsInternal(that);
}

private boolean equalsInternal(Attributes that) {
    if (size() != that.size()) return false;

    for (int i = 0; i < size(); i++) {
        String key = keys[i];
        assert key != null;
        if (isInternalKey(key)) continue;

        int here = 0, there = 0;
        for (int j = 0; j < size(); j++) {
            if (key.equals(keys[j]) && Objects.equals(vals[i], vals[j])) here++;
        }
        for (int j = 0; j < that.size; j++) {
            if (key.equals(that.keys[j]) && Objects.equals(vals[i], that.vals[j])) there++;
        }
        if (here != there) return false;
    }
    return true;
}

private int calculateHashCode() {
    int result = 0;
    for (int i = 0; i < size(); i++) {
        String key = keys[i];
        assert key != null;
        if (!isInternalKey(key))
            result += 31 * key.hashCode() + Objects.hashCode(vals[i]);
    }
    return result;
}

@Override
public int hashCode() {
    return calculateHashCode();
}