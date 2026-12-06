public class NodeTraversor {
    // cursor state
    private static final byte VisitHead = 0;
    private static final byte AfterHead = 1;
    private static final byte VisitTail = 2;

    private NodeTraversor() {} // Não permite instanciar a classe

    /**
     * Recupera o próximo irmão de um nó.
     * @param node Nó para buscar o próximo irmão.
     * @return O próximo irmão do nó, ou null se não houver.
     */
    private static Node getNextSibling(Node node) {
        Node parent = node.parentNode();
        if (parent == null) return null;
        Node nextSibling = parent.childNode(node.siblingIndex() + 1);
        return nextSibling;
    }

    /**
     * Recupera o próximo filho de um nó.
     * @param node Nó para buscar o próximo filho.
     * @return O próximo filho do nó, ou null se não houver.
     */
    private static Node getNextChild(Node node) {
        Node child = node.childNode(0);
        while (child != null) {
            Node nextChild = child.childNode(0);
            if (nextChild != null) return nextChild;
            child = child.nextSibling();
        }
        return null;
    }

    /**
     * Recupera o próximo irmão de um nó, considerando o cursor.
     * @param node Nó para buscar o próximo irmão.
     * @param cursor Estado do cursor.
     * @return O próximo irmão do nó, ou null se não houver.
     */
    private static Node getNextSibling(Node node, byte cursor) {
        switch (cursor) {
            case VisitHead:
                return getNextSibling(node);
            case AfterHead:
                return getNextChild(node);
            case VisitTail:
                return node.nextSibling();
            default:
                throw new AssertionError("Invalid cursor state");
        }
    }

    /**
     * Executa a visita em profundidade de um nó e seus descendentes.
     * @param visitor Visita de nós.
     * @param root Nó raiz da visita.
     */
    public static void traverse(NodeVisitor visitor, Node root) {
        Validate.notNull(visitor);
        Validate.notNull(root);
        Node node = root;
        final Node rootNext = root.nextSibling(); // não percorrer irmãos além do nó raiz
        int depth = 0;
        byte state = VisitHead;

        while (true) {
            if (state == VisitHead) {
                // snapshot do posição do cursor para recuperar se a visita mudar a estrutura:
                Node parent = node.parentNode();
                Node next = node.nextSibling();
                int sibIndex = parent != null ? node.siblingIndex() : 0;

                visitor.head(node, depth);

                // alterações estruturais?
                if (parent != null && node.parentNode() != parent) { // removido / substituído / movido
                    Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
                    // ^^ o nó que agora está na posição do nó atual
                    Node boundary = depth == 0 ? rootNext : next;   // não avançar além do nó atual ao continuar
                    if (occupant != null && occupant != boundary) {
                        node = occupant;
                        state = AfterHead;                          // continuar a partir daquele slot sem re-visitá-lo
                    } else if (depth == 0) {                        // raiz detida ou substituída
                        break;
                    } else if (next != null && next.parentNode() == parent) {
                        node = next;                                // slot vazio ou deslocado para o próximo original, visitá-lo
                    } else {                                        // último filho removido; visitar o pai em seguida
                        node = parent;
                        depth--;
                        state = VisitTail;
                    }
                } else {
                    state = AfterHead;
                }
                continue;                                           // próxima iteração trata o nó atualizado e estado
            }

            if (state == AfterHead && node.childNodeSize() > 0) { // descer nos filhos atuais
                node = node.childNode(0);
                depth++;
                state = VisitHead;
                continue;
            }

            visitor.tail(node, depth);

            Node next = node.nextSibling();
            if (depth == 0) {
                if (next == null || next == rootNext) break; // feito com o range original da raiz
                node = next;
                state = VisitHead;
            } else if (next != null) { // percorrer irmãos
                node = next;
                state = VisitHead;
            } else {                // não há irmãos restantes; subir
                node = node.parentNode();
                depth--;
                state = VisitTail;
            }
        }
    }
}