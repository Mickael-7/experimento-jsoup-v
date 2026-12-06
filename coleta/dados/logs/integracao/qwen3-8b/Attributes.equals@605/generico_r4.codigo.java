@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;
    if (size() != that.size()) return false;

    for (int i = 0; i < size; i++) {
        String key = keys[i];
        if (isInternalKey(key)) continue;

        if (!keyExistsInOther(key, that)) return false;
    }

    return true;
}

private boolean keyExistsInOther(String key, Attributes other) {
    int indexInOther = other.indexOfKey(key);
    if (indexInOther == NotFound) return false;

    String valueInThis = (String) vals[indexInOther];
    String valueInOther = (String) other.vals[indexInOther];

    return valueInThis != null && valueInOther != null && valueInThis.equals(valueInOther);
}