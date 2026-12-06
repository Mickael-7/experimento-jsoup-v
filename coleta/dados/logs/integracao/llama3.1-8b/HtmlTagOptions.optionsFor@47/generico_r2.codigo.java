private static final String[] IMPLIED_END_TAGS = ImpliedEndTags;
private static final String[] THOROUGH_IMPLIED_END_TAGS = ThoroughImpliedEndTags;
private static final String[] SCOPE_TAGS = ScopeTags;
private static final String[] LIST_SCOPE_TAGS = ListScopeTags;
private static final String[] BUTTON_SCOPE_TAGS = ButtonScopeTags;
private static final String[] TABLE_SCOPE_TAGS = TableScopeTags;
private static final String[] SPECIAL_TAGS = SpecialTags;

static int optionsFor(String normalName, String namespace) {
    int options = 0;

    switch (namespace) {
        case NamespaceHtml:
            options |= checkTags(normalName, IMPLIED_END_TAGS, ImpliedEnd)
                    | checkTags(normalName, THOROUGH_IMPLIED_END_TAGS, ThoroughImpliedEnd)
                    | checkTags(normalName, SCOPE_TAGS, Scope)
                    | checkTags(normalName, LIST_SCOPE_TAGS, ListScope)
                    | checkTags(normalName, BUTTON_SCOPE_TAGS, ButtonScope)
                    | checkTags(normalName, TABLE_SCOPE_TAGS, TableScope)
                    | checkTags(normalName, SPECIAL_TAGS, Special);
            break;
        case NamespaceMathml:
            options |= checkTags(normalName, MathScopeTags, Scope | Special);
            break;
        case NamespaceSvg:
            options |= checkTags(normalName, SvgScopeTags, Scope | Special);
            break;
    }

    return options;
}

private static int checkTags(String normalName, String[] tags, int option) {
    return StringUtil.inSorted(normalName, tags) ? option : 0;
}