@Override
public boolean equals(@Nullable Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Attributes that = (Attributes) o;

    // Verificar se o tamanho do conjunto de atributos é igual
    if (size() != that.size()) return false;

    // Verificar se os atributos são iguais
    return Arrays.equals(keys, that.keys) && Arrays.equals(vals, that.vals);
}