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

        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) {
            continue;
        }

        if (el.nameIs("select")) {
            addSelectOptions(data, name, el);
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            addCheckedInput(data, name, el);
        } else {
            addStandardInput(data, name, el);
        }
    }

    return data;
}

private void addSelectOptions(ArrayList<Connection.KeyVal> data, String name, Element el) {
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
}

private void addCheckedInput(ArrayList<Connection.KeyVal> data, String name, Element el) {
    if (el.hasAttr("checked")) {
        String val = el.val();
        data.add(HttpConnection.KeyVal.create(name, val.isEmpty() ? "on" : val));
    }
}

private void addStandardInput(ArrayList<Connection.KeyVal> data, String name, Element el) {
    data.add(HttpConnection.KeyVal.create(name, el.val()));
}