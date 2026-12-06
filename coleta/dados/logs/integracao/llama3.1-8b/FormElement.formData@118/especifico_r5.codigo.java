/**
 * Get the data that this form submits. The returned list is a copy of the data, and changes to the contents of the
 * list will not be reflected in the DOM.
 * @return a list of key vals
 */
public List<Connection.KeyVal> formData() {
    ArrayList<Connection.KeyVal> data = new ArrayList<>();

    Elements formEls = elements();
    for (Element el: formEls) {
        if (!isFormSubmittable(el)) continue;
        if (isDisabled(el)) continue;

        String name = el.attr("name");
        if (name.length() == 0) continue;
        String type = el.attr("type");

        if (isNonSubmitableInput(type)) continue;

        data.add(createDataFromElement(el, name, type));
    }
    return data;
}

private boolean isFormSubmittable(Element el) {
    return el.tag().isFormSubmittable();
}

private boolean isDisabled(Element el) {
    return el.hasAttr("disabled");
}

private boolean isNonSubmitableInput(String type) {
    return type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image");
}

private Connection.KeyVal createDataFromElement(Element el, String name, String type) {
    if (el.nameIs("select")) {
        return createDataFromSelect(el, name);
    } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
        return createDataFromCheckboxOrRadio(el, name);
    } else {
        return createKeyVal(name, el.val());
    }
}

private Connection.KeyVal createDataFromSelect(Element el, String name) {
    Elements options = el.select("option[selected]");
    boolean set = false;
    List<Connection.KeyVal> list = new ArrayList<>();
    for (Element option: options) {
        list.add(createKeyVal(name, option.val()));
        set = true;
    }
    if (!set) {
        Element option = el.selectFirst("option");
        if (option != null) {
            list.add(createKeyVal(name, option.val()));
        }
    }
    return list.isEmpty() ? createKeyVal(name, "") : list.get(0);
}

private Connection.KeyVal createDataFromCheckboxOrRadio(Element el, String name) {
    if (el.hasAttr("checked")) {
        return createKeyVal(name, el.val().length() >  0 ? el.val() : "on");
    } else {
        return createKeyVal(name, "");
    }
}

private Connection.KeyVal createKeyVal(String name, String value) {
    return HttpConnection.KeyVal.create(name, value);
}