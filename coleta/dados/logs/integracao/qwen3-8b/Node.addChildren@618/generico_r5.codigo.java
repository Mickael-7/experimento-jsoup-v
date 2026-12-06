    protected void addChildren(int index, Node... children) {
        Validate.notNull(children);
        if (children.length == 0) return;
        validateChildren(children);

        final List<Node> nodes = ensureChildNodes();
        assert this instanceof Element;
        Element parent = (Element) this;

        // Fast path for wrapping case
        final Node firstParent = children[0].parent();
        if (firstParent != null && firstParent.childNodeSize() == children.length) {
            boolean sameList = true;
            final List<Node> firstParentNodes = firstParent.ensureChildNodes();
            int i = children.length;
            while (i-- > 0) {
                if (children[i] != firstParentNodes.get(i)) {
                    sameList = false;
                    break;
                }
            }
            if (sameList) {
                firstParent.empty();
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

        for (Node child : children) {
            child.setParentNodeUnchecked(parent);
        }
        nodes.addAll(index, Arrays.asList(children));
        if (parent.hasValidChildren()) {
            parent.reindexChildren(index);
        }
    }