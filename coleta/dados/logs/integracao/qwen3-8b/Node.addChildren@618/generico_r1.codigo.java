    /**
     * Add the specified children to this node at the given index.
     * @param index the index at which to add the children
     * @param children the children to add
     */
    public void addChildren(int index, Node... children) {
        Validate.notNull(children);
        if (children.length == 0) return;
        validateChildren(children);

        final List<Node> nodes = ensureChildNodes();
        assert this instanceof Element;
        Element parent = (Element) this;

        // Fast path - if used as a wrap (index=0, children = child[0].parent.children - do in-place
        final Node firstParent = children[0].parent();
        if (firstParent != null && firstParent.childNodeSize() == children.length) {
            boolean sameList = true;
            final List<Node> firstParentNodes = firstParent.ensureChildNodes();
            // Identity check contents to see if same
            int i = children.length;
            while (i-- > 0) {
                if (children[i] != firstParentNodes.get(i)) {
                    sameList = false;
                    break;
                }
            }
            if (sameList) { // Moving, so OK to empty firstParent and short-circuit
                firstParent.empty();
                nodes.addAll(index, Arrays.asList(children));
                i = children.length;
                while (i-- > 0) {
                    children[i].setParentNodeUnchecked(parent);
                }
                if (parent.hasValidChildren())
                    parent.reindexChildren(index);
                return;
            }
        }

        for (Node child : children) {
            child.setParentNodeUnchecked(parent);
        }
        nodes.addAll(index, Arrays.asList(children));
        // Detaching incoming siblings may have invalidated the unchanged prefix
        if (parent.hasValidChildren())
            parent.reindexChildren(index);
    }