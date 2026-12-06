static int optionsFor(String normalName, String namespace) {
    int options = 0;
    if (isHtmlNamespace(namespace)) {
        options |= getHtmlOptions(normalName);
    } else if (isMathmlNamespace(namespace)) {
        options |= getMathmlOptions(normalName);
    } else if (isSvgNamespace(namespace)) {
        options |= getSvgOptions(normalName);
    }
    return options;
}

private static int getHtmlOptions(String normalName) {
    int options = 0;
    if (isImpliedEnd(normalName))         options |= ImpliedEnd;
    if (isThoroughImpliedEnd(normalName)) options |= ThoroughImpliedEnd;
    if (isScope(normalName))              options |= Scope;
    if (isListScope(normalName))          options |= ListScope;
    if (isButtonScope(normalName))        options |= ButtonScope;
    if (isTableScope(normalName))         options |= TableScope;
    if (isSpecial(normalName))            options |= Special;
    return options;
}

private static int getMathmlOptions(String normalName) {
    if (isMathScope(normalName)) {
        return Scope | Special;
    }
    return 0;
}

private static int getSvgOptions(String normalName) {
    if (isSvgScope(normalName)) {
        return Scope | Special;
    }
    return 0;
}

private static boolean isHtmlNamespace(String namespace) {
    return NamespaceHtml.equals(namespace);
}

private static boolean isMathmlNamespace(String namespace) {
    return NamespaceMathml.equals(namespace);
}

private static boolean isSvgNamespace(String namespace) {
    return NamespaceSvg.equals(namespace);
}

private static boolean isImpliedEnd(String normalName) {
    return StringUtil.inSorted(normalName, ImpliedEndTags);
}

private static boolean isThoroughImpliedEnd(String normalName) {
    return StringUtil.inSorted(normalName, ThoroughImpliedEndTags);
}

private static boolean isScope(String normalName) {
    return StringUtil.inSorted(normalName, ScopeTags);
}

private static boolean isListScope(String normalName) {
    return StringUtil.inSorted(normalName, ListScopeTags);
}

private static boolean isButtonScope(String normalName) {
    return StringUtil.inSorted(normalName, ButtonScopeTags);
}

private static boolean isTableScope(String normalName) {
    return StringUtil.inSorted(normalName, TableScopeTags);
}

private static boolean isSpecial(String normalName) {
    return StringUtil.inSorted(normalName, SpecialTags);
}

private static boolean isMathScope(String normalName) {
    return StringUtil.inSorted(normalName, MathScopeTags);
}

private static boolean isSvgScope(String normalName) {
    return StringUtil.inSorted(normalName, SvgScopeTags);
}