public List<Connection.KeyVal> formData() {
    return collectFormData(elements());
}

private List<Connection.KeyVal> collectFormData(Elements formEls) {
    ArrayList<Connection.KeyVal> data = new ArrayList<>();

    for (Element el : formEls) {
        if (!el.tag().isFormSubmittable()) continue;
        if (el.hasAttr("disabled")) continue;

        String name = el.attr("name");
        if (name.isEmpty()) continue;

        String type = el.attr("type");
        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) continue;

        if (el.nameIs("select")) {
            addSelectOptions(data, name, el);
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            addCheckboxOrRadio(data, name, el);
        } else {
            data.add(HttpConnection.KeyVal.create(name, el.val()));
        }
    }

    return data;
}

private void addSelectOptions(ArrayList<Connection.KeyVal> data, String name, Element el) {
    Elements selectedOptions = el.select("option[selected]");
    boolean hasSelected = !selectedOptions.isEmpty();

    for (Element option : selectedOptions) {
        data.add(HttpConnection.KeyVal.create(name, option.val()));
    }

    if (!hasSelected) {
        Element defaultOption = el.selectFirst("option");
        if (defaultOption != null) {
            data.add(HttpConnection.KeyVal.create(name, defaultOption.val()));
        }
    }
}

private void addCheckboxOrRadio(ArrayList<Connection.KeyVal> data, String name, Element el) {
    if (el.hasAttr("checked")) {
        String value = el.val().length() > 0 ? el.val() : "on";
        data.add(HttpConnection.KeyVal.create(name, value));
    }
}