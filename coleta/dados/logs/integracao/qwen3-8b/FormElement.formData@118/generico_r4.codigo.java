public List<Connection.KeyVal> formData() {
    return collectFormData(elements());
}

private List<Connection.KeyVal> collectFormData(Elements formEls) {
    ArrayList<Connection.KeyVal> data = new ArrayList<>();

    for (Element el : formEls) {
        if (!el.tag().isFormSubmittable()) {
            continue;
        }

        if (el.hasAttr("disabled")) {
            continue;
        }

        String name = el.attr("name");
        if (name.isEmpty()) {
            continue;
        }

        String type = el.attr("type");

        if (isSubmitButton(type)) {
            continue;
        }

        if (el.nameIs("select")) {
            addSelectFormData(data, name, el);
        } else if (isCheckboxOrRadio(type)) {
            addCheckboxOrRadioFormData(data, name, el);
        } else {
            addStandardFormData(data, name, el);
        }
    }

    return data;
}

private boolean isSubmitButton(String type) {
    return type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image");
}

private boolean isCheckboxOrRadio(String type) {
    return type.equalsIgnoreCase("checkbox") || type.equalsIgnoreCase("radio");
}

private void addSelectFormData(ArrayList<Connection.KeyVal> data, String name, Element el) {
    Elements options = el.select("option[selected]");
    boolean hasSelected = !options.isEmpty();

    for (Element option : options) {
        data.add(HttpConnection.KeyVal.create(name, option.val()));
    }

    if (!hasSelected) {
        Element defaultOption = el.selectFirst("option");
        if (defaultOption != null) {
            data.add(HttpConnection.KeyVal.create(name, defaultOption.val()));
        }
    }
}

private void addCheckboxOrRadioFormData(ArrayList<Connection.KeyVal> data, String name, Element el) {
    if (el.hasAttr("checked")) {
        String value = el.val();
        data.add(HttpConnection.KeyVal.create(name, value.isEmpty() ? "on" : value));
    }
}

private void addStandardFormData(ArrayList<Connection.KeyVal> data, String name, Element el) {
    data.add(HttpConnection.KeyVal.create(name, el.val()));
}