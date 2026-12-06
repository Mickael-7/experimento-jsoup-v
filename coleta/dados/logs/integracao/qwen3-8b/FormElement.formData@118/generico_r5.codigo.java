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
        if (isSubmitButton(type)) {
            continue;
        }

        if (el.nameIs("select")) {
            data = addSelectOptions(data, name, el);
        } else if (isCheckboxOrRadio(type)) {
            data = addCheckboxOrRadio(data, name, el);
        } else {
            data.add(HttpConnection.KeyVal.create(name, el.val()));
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

private ArrayList<Connection.KeyVal> addSelectOptions(ArrayList<Connection.KeyVal> data, String name, Element el) {
    Elements options = el.select("option[selected]");
    boolean set = false;

    for (Element option : options) {
        data.add(HttpConnection.KeyVal.create(name, option.val()));
        set = true;
    }

    if (!set) {
        Element option = el.selectFirst("option");
        if (option != null) {
            data.add(HttpConnection.KeyVal.create(name, option.val()));
        }
    }

    return data;
}

private ArrayList<Connection.KeyVal> addCheckboxOrRadio(ArrayList<Connection.KeyVal> data, String name, Element el) {
    if (el.hasAttr("checked")) {
        String val = el.val().length() > 0 ? el.val() : "on";
        data.add(HttpConnection.KeyVal.create(name, val));
    }

    return data;
}