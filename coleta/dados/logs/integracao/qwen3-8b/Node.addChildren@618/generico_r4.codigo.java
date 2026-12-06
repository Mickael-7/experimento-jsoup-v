    protected void addChildren(int index, Node... children) {
        Validate.notNull(children);
        if (children.length == 0) return;
        validateChildren(children);

        final List<Node> nodes = ensureChildNodes();
        assert this instanceof Element;
        Element parent = (Element) this;

        // Fast path for wrapping case
        if (index == 0 && children.length > 0) {
            Node firstChild = children[0];
            if (firstChild != null && firstChild.parent() != null && firstChild.parent().childNodeSize() == children.length) {
                List<Node> firstParentNodes = firstChild.parent().ensureChildNodes();
                boolean sameList = true;
                for (int i = 0; i < children.length; i++) {
                    if (children[i] != firstParentNodes.get(i)) {
                        sameList = false;
                        break;
                    }
                }
                if (sameList) {
                    firstChild.parent().empty();
                    nodes.addAll(index, Arrays.asList(children));
                    for (Node child : children) {
                        child.setParentNodeUnchecked(parent);
                    }
                    if (parent.hasValidChildren()) {
                        parent.reindexChildren(index);
                    }
                    return;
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