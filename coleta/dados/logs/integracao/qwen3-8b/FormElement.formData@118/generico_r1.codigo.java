public List<Connection.KeyVal> formData() {
    return collectFormData(elements());
}

private List<Connection.KeyVal> collectFormData(Elements elements) {
    ArrayList<Connection.KeyVal> data = new ArrayList<>();

    for (Element el : elements) {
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

        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) {
            continue;
        }

        if (el.nameIs("select")) {
            addSelectFormData(data, name, el);
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            addCheckboxOrRadioFormData(data, name, el);
        } else {
            data.add(HttpConnection.KeyVal.create(name, el.val()));
        }
    }

    return data;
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