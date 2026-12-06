private List<Connection.KeyVal> getCheckboxRadioValues(Element el) {
    if ("checkbox".equalsIgnoreCase(el.attr("type")) || "radio".equalsIgnoreCase(el.attr("type"))) {
        if (el.hasAttr("checked")) {
            final String val = el.val().length() > 0 ? el.val() : "on";
            return Collections.singletonList(HttpConnection.KeyVal.create(el.attr("name"), val));
        }
    }
    return Collections.emptyList();
}

private List<Connection.KeyVal> getSelectValues(Element el) {
    Elements options = el.select("option[selected]");
    if (options.isEmpty()) {
        Element option = el.selectFirst("option");
        if (option != null) {
            return Collections.singletonList(HttpConnection.KeyVal.create(el.attr("name"), option.val()));
        }
    } else {
        List<Connection.KeyVal> data = new ArrayList<>();
        for (Element option : options) {
            data.add(HttpConnection.KeyVal.create(el.attr("name"), option.val()));
        }
        return data;
    }
    return Collections.emptyList();
}

private List<Connection.KeyVal> getFormValues(Element el) {
    String name = el.attr("name");
    if (name.length() == 0) return Collections.emptyList();

    String type = el.attr("type");

    if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) return Collections.emptyList();

    if (el.nameIs("select")) {
        return getSelectValues(el);
    } else if (type.equalsIgnoreCase("checkbox") || type.equalsIgnoreCase("radio")) {
        return getCheckboxRadioValues(el);
    } else {
        return Collections.singletonList(HttpConnection.KeyVal.create(name, el.val()));
    }
}

public List<Connection.KeyVal> formData() {
    ArrayList<Connection.KeyVal> data = new ArrayList<>();

    Elements formEls = elements();
    for (Element el : formEls) {
        if (!el.tag().isFormSubmittable()) continue; // contents are form listable, superset of submitable
        if (el.hasAttr("disabled")) continue; // skip disabled form inputs

        data.addAll(getFormValues(el));
    }

    return data;
}