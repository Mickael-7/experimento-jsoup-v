private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node.childNodeSize() > 0) {
            // Descendo os filhos do nó atual
            Node child = node.childNode(0);
            // Verificando se o filho é da classe desejada
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            // Caso contrário, prosseguindo com o filho
            node = child;
        } else if (root.equals(node)) {
            // Chegou ao nó raiz, não há mais filhos a visitar
            return null;
        } else if (node.nextSibling() != null) {
            // Pula para o próximo irmão do nó atual
            node = node.nextSibling();
        } else {
            // Pula para o pai do nó atual
            node = node.parent();
            // Se o pai é nulo ou é o nó raiz, significa que não há mais nós a visitar
            if (node == null || root.equals(node)) {
                return null;
            }
            // Verificando se o pai tem próximo irmão
            if (node.nextSibling() != null) {
                // Pula para o próximo irmão do pai
                node = node.nextSibling();
                break;
            }
        }
    }
}

private @Nullable T findNextNodeInCurrentSibling() {
    // Verificando se o nó atual tem próximo irmão
    if (node.nextSibling() != null) {
        // Pula para o próximo irmão do nó atual
        Node sibling = node.nextSibling();
        // Verificando se o próximo irmão é da classe desejada
        if (type.isInstance(sibling)) {
            return type.cast(sibling);
        }
    }
    return null;
}

private @Nullable T findNextNodeInParent() {
    // Pula para o pai do nó atual
    Node parent = node.parent();
    // Se o pai é nulo ou é o nó raiz, significa que não há mais nós a visitar
    if (parent == null || root.equals(parent)) {
        return null;
    }
    // Verificando se o pai tem próximo irmão
    if (parent.nextSibling() != null) {
        // Pula para o próximo irmão do pai
        Node sibling = parent.nextSibling();
        // Verificando se o próximo irmão é da classe desejada
        if (type.isInstance(sibling)) {
            return type.cast(sibling);
        }
    }
    return null;
}

private @Nullable T findNextNodeInCurrentChild() {
    // Verificando se o nó atual tem filhos
    if (node.childNodeSize() > 0) {
        // Descendo os filhos do nó atual
        Node child = node.childNode(0);
        // Verificando se o filho é da classe desejada
        if (type.isInstance(child)) {
            return type.cast(child);
        }
    }
    return null;
}

private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node == null) {
            return null;
        }
        // Verificando se o nó atual é da classe desejada
        if (type.isInstance(node)) {
            return type.cast(node);
        }
        // Verificando se o nó atual tem próximo irmão
        if (node.nextSibling() != null) {
            // Pula para o próximo irmão do nó atual
            node = node.nextSibling();
        } else {
            // Pula para o pai do nó atual
            node = node.parent();
            // Se o pai é nulo, significa que não há mais nós a visitar
            if (node == null) {
                return null;
            }
        }
    }
}

private void maybeFindNext() {
    if (next != null) return;

    // Verificando se o nó atual foi removido ou substituído
    if (currentParent != null && !current.hasParent()) {
        current = previous;
    }

    // Procurando o próximo nó
    next = findNextNode();
}