/**
 * Verifica se o nó atual deve ser removido.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser removido, false caso contrário.
 */
private static boolean shouldRemoveNode(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    return result == FilterResult.REMOVE;
}

/**
 * Verifica se o nó atual deve ser continuado.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser continuado, false caso contrário.
 */
private static boolean shouldContinueNode(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    return result == FilterResult.CONTINUE;
}

/**
 * Verifica se os filhos do nó atual devem ser continuados.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se os filhos devem ser continuados, false caso contrário.
 */
private static boolean shouldContinueChildren(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    return result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN;
}

/**
 * Verifica se o nó atual deve ser parado.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser parado, false caso contrário.
 */
private static boolean shouldStopNode(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    return result == FilterResult.STOP;
}

/**
 * Verifica se o nó atual deve ser continuado após a visita de seus filhos.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser continuado, false caso contrário.
 */
private static boolean shouldContinueAfterChildren(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.tail(node, depth);
    return result == FilterResult.CONTINUE;
}

/**
 * Verifica se o nó atual deve ser parado após a visita de seus filhos.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser parado, false caso contrário.
 */
private static boolean shouldStopAfterChildren(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.tail(node, depth);
    return result == FilterResult.STOP;
}

/**
 * Realiza uma busca profunda controllável dos nós.
 * 
 * @param filter O filtro de nós.
 * @param root O nó raiz.
 * @return O resultado da busca.
 */
public static FilterResult filter(NodeFilter filter, Node root) {
    Node node = root;
    int depth = 0;

    while (node != null) {
        if (shouldStopNode(filter, node, depth)) {
            return FilterResult.STOP;
        }

        if (shouldContinueChildren(filter, node, depth)) {
            node = node.childNode(0);
            depth++;
            continue;
        }

        if (shouldStopAfterChildren(filter, node, depth)) {
            return FilterResult.STOP;
        }

        Node prev = node;
        node = node.parentNode();
        depth--;

        if (shouldRemoveNode(filter, node, depth)) {
            prev.remove();
        }

        if (node == null || (node.nextSibling() == null && depth > 0)) {
            break;
        }
    }

    return FilterResult.CONTINUE;
}