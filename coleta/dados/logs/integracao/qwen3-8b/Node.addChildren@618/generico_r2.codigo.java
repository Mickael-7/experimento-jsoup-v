    protected void addChildren(int index, Node... children) {
        Validate.notNull(children);
        if (children.length == 0) return;
        validateChildren(children);

        final List<Node> nodes = ensureChildNodes();
        assert this instanceof Element;
        Element parent = (Element) this;

        // Fast path for wrapping scenario
        if (index == 0 && children.length > 0) {
            Node firstChild = children[0];
            if (firstChild != null && firstChild.parentNode != null && firstChild.parentNode == parent) {
                List<Node> firstParentChildren = firstChild.parentNode.ensureChildNodes();
                if (firstParentChildren.size() == children.length) {
                    boolean sameList = true;
                    for (int i = 0; i < children.length; i++) {
                        if (children[i] != firstParentChildren.get(i)) {
                            sameList = false;
                            break;
                        }
                    }
                    if (sameList) {
                        firstChild.parentNode.empty();
                        nodes.addAll(0, Arrays.asList(children));
                        for (Node child : children) {
                            child.setParentNodeUnchecked(parent);
                        }
                        if (parent.hasValidChildren()) {
                            parent.reindexChildren(0);
                        }
                        return;
                    }
                }
            }
        }

        for (Node child : children) {
            child.setParentNodeUnchecked(parent);
        }
        nodes.addAll(index, Arrays.asList(children));
        if (parent.hasValidChildren()) {
            parent.reindexChildren(index);
        }
    }