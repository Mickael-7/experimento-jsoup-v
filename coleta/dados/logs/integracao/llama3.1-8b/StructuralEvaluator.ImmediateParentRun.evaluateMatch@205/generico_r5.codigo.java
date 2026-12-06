@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (node == root && !web) {
        // não pode ser igual ao root para não sobrescrever o próprio root
        return false;
    }

    Evaluator lastEvaluator = evaluators.get(evaluators.size() - 1);
    boolean matches = anchor != null && node instanceof LeafNode ?
            lastEvaluator.matchesRelative(root, node, anchor) : lastEvaluator.matches(root, node, anchor);

    if (matches) {
        // se já encontrou um match, não precisa procurar mais
        return true;
    }

    // se não encontrou, precisa procurar os outros elementos
    for (int i = evaluators.size() - 2; i >= 0; --i) {
        Evaluator eval = evaluators.get(i);
        Node parent = node.parent();
        if (parent == null) {
            // se não há mais nenhum pai, não há mais nada a procurar
            return false;
        }

        boolean matchesParent = anchor != null && parent instanceof LeafNode ?
                eval.matchesRelative(root, parent, anchor) : eval.matches(root, parent, anchor);
        if (!matchesParent) {
            // se não encontrou o pai, não precisa procurar mais
            return false;
        }

        node = parent;
    }

    return true;
}