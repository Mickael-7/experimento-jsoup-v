// Novo método para calcular se um elemento é filho de outro
private boolean isChild(Element root, Node node) {
    while (node != null) {
        if (node == root) {
            return true;
        }
        node = node.parent();
    }
    return false;
}

// Novo método para calcular a profundidade de um elemento
private int getDepth(Element element) {
    int depth = 0;
    Node node = element;
    while (node != null) {
        depth++;
        node = node.parent();
    }
    return depth;
}

// Refatorado do método evaluateMatch
@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (!web && root == node) {
        return false;
    }

    // Verifica se o elemento está em uma posição que não pode ser mãe do root
    if (isChild(root, node)) {
        return false;
    }

    // Verifica se o elemento é um parent do root
    if (isChild(root, node.parent())) {
        return false;
    }

    // Verifica se o elemento é o root
    if (root == node) {
        return false;
    }

    // Verifica se o elemento é filho do root
    if (node.parent() == root) {
        return true;
    }

    // Verifica se o elemento é o último filho do root
    if (node.parent() == root && node.nextSibling() == null) {
        return true;
    }

    // Verifica se o elemento é igual ao root
    if (node == root) {
        return true;
    }

    // Verifica se o elemento é um antecessor do root
    if (getDepth(node) > getDepth(root)) {
        return true;
    }

    // Verifica se o elemento é igual ao pai do root
    if (node == root.parent()) {
        return true;
    }

    // Verifica se o elemento é o último antecessor do root
    if (node == root.parent() && root.parent() == node.parent()) {
        return true;
    }

    return false;
}