private static final String NamespaceHtml = "html";
private static final String NamespaceMathml = "mathml";
private static final String NamespaceSvg = "svg";

private static final String[] ImpliedEndHtmlTags = ImpliedEndTags;
private static final String[] ThoroughImpliedEndHtmlTags = ThoroughImpliedEndTags;
private static final String[] ScopeHtmlTags = ScopeTags;
private static final String[] ListScopeHtmlTags = ListScopeTags;
private static final String[] ButtonScopeHtmlTags = ButtonScopeTags;
private static final String[] TableScopeHtmlTags = TableScopeTags;
private static final String[] SpecialHtmlTags = SpecialTags;

private static final String[] MathScopeTags = MathScopeTags;
private static final String[] SvgScopeTags = SvgScopeTags;

static int getImpliedEndOption(String normalName) {
    return StringUtil.inSorted(normalName, ImpliedEndHtmlTags) ? ImpliedEnd : 0;
}

static int getThoroughImpliedEndOption(String normalName) {
    return StringUtil.inSorted(normalName, ThoroughImpliedEndHtmlTags) ? ThoroughImpliedEnd : 0;
}

static int getScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, ScopeHtmlTags) ? Scope : 0;
}

static int getListScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, ListScopeHtmlTags) ? ListScope : 0;
}

static int getButtonScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, ButtonScopeHtmlTags) ? ButtonScope : 0;
}

static int getTableScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, TableScopeHtmlTags) ? TableScope : 0;
}

static int getSpecialOption(String normalName) {
    return StringUtil.inSorted(normalName, SpecialHtmlTags) ? Special : 0;
}

static int getMathScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, MathScopeTags) ? (Scope | Special) : 0;
}

static int getSvgScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, SvgScopeTags) ? (Scope | Special) : 0;
}

static int optionsFor(String normalName, String namespace) {
    int options = 0;

    switch (namespace) {
        case NamespaceHtml:
            options |= getImpliedEndOption(normalName);
            options |= getThoroughImpliedEndOption(normalName);
            options |= getScopeOption(normalName);
            options |= getListScopeOption(normalName);
            options |= getButtonScopeOption(normalName);
            options |= getTableScopeOption(normalName);
            options |= getSpecialOption(normalName);
            break;
        case NamespaceMathml:
            options |= getMathScopeOption(normalName);
            break;
        case NamespaceSvg:
            options |= getSvgScopeOption(normalName);
            break;
    }

    return options;
}