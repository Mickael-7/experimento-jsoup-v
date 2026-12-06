@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;

    Attributes that = (Attributes) o;
    if (size() != that.size()) return false;

    // Create a map of attribute names to their indices in the keys array
    Map<String, Integer> keyToIndex = new HashMap<>();
    for (int i = 0; i < size; i++) {
        keyToIndex.put(keys[i], i);
    }

    // Compare the attributes of this and the other attributes
    for (int i = 0; i < size; i++) {
        String key = keys[i];
        if (isInternalKey(key)) continue;

        // Get the index of the key in the other attributes
        Integer index = keyToIndex.get(that.keys[i]);
        if (index == null) return false;

        // Compare the values at the indices
        if (!Objects.equals(vals[i], that.vals[index])) return false;
    }

    // If all attributes match, return true
    return true;
}

@Override
public int hashCode() {
    int result = 0;
    Map<String, Integer> keyToIndex = new HashMap<>();
    for (int i = 0; i < size; i++) {
        keyToIndex.put(keys[i], i);
    }

    for (int i = 0; i < size; i++) {
        String key = keys[i];
        if (isInternalKey(key)) continue;

        // Get the index of the key in the other attributes
        Integer index = keyToIndex.get(keys[i]);
        if (index == null) continue;

        // Add the hash code of the key and value to the result
        result += 31 * key.hashCode() + Objects.hashCode(vals[i]);
    }

    return result;
}