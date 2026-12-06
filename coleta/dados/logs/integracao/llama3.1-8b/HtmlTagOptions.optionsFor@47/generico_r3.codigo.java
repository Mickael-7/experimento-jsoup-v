/**
 * Get parser options for a tag's normalized name and namespace.
 */
static int optionsFor(String normalName, String namespace) {
    int options = 0;
    Namespace namespaceEnum = Namespace.valueOf(namespace);

    if (namespaceEnum == Namespace.Html) {
        options |= calculateHtmlOptions(normalName);
    } else if (namespaceEnum == Namespace.Mathml) {
        options |= calculateMathmlOptions(normalName);
    } else if (namespaceEnum == Namespace.Svg) {
        options |= calculateSvgOptions(normalName);
    }

    return options;
}

/**
 * Calculate parser options for a tag in the HTML namespace.
 */
private static int calculateHtmlOptions(String normalName) {
    int options = 0;

    if (StringUtil.inSorted(normalName, ImpliedEndTags))         options |= ImpliedEnd;
    if (StringUtil.inSorted(normalName, ThoroughImpliedEndTags)) options |= ThoroughImpliedEnd;
    if (StringUtil.inSorted(normalName, ScopeTags))              options |= Scope;
    if (StringUtil.inSorted(normalName, ListScopeTags))          options |= ListScope;
    if (StringUtil.inSorted(normalName, ButtonScopeTags))        options |= ButtonScope;
    if (StringUtil.inSorted(normalName, TableScopeTags))         options |= TableScope;
    if (StringUtil.inSorted(normalName, SpecialTags))            options |= Special;

    return options;
}

/**
 * Calculate parser options for a tag in the MathML namespace.
 */
private static int calculateMathmlOptions(String normalName) {
    int options = 0;

    if (StringUtil.inSorted(normalName, MathScopeTags))          options |= Scope | Special;

    return options;
}

/**
 * Calculate parser options for a tag in the SVG namespace.
 */
private static int calculateSvgOptions(String normalName) {
    int options = 0;

    if (StringUtil.inSorted(normalName, SvgScopeTags))           options |= Scope | Special;

    return options;
}