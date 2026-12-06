public List<Connection.KeyVal> formData() {
    List<Connection.KeyVal> data = new ArrayList<>();
    Elements formEls = elements();
    for (Element el : formEls) {
        if (!el.tag().isFormSubmittable()) continue;
        if (el.hasAttr("disabled")) continue;
        String name = el.attr("name");
        if (name.length() == 0) continue;
        String type = el.attr("type");

        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) continue;

        if (el.nameIs("select")) {
            populateSelectData(data, el);
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            populateCheckboxRadioData(data, el);
        } else {
            populateNormalData(data, el);
        }
    }
    return data;
}

private void populateNormalData(List<Connection.KeyVal> data, Element el) {
    String name = el.attr("name");
    String value = el.val();
    if (value.length() > 0) {
        data.add(HttpConnection.KeyVal.create(name, value));
    }
}

private void populateCheckboxRadioData(List<Connection.KeyVal> data, Element el) {
    if (el.hasAttr("checked")) {
        String name = el.attr("name");
        String value = el.val().length() > 0 ? el.val() : "on";
        data.add(HttpConnection.KeyVal.create(name, value));
    }
}

private void populateSelectData(List<Connection.KeyVal> data, Element el) {
    Elements selectedOptions = el.select("option[selected]");
    if (!selectedOptions.isEmpty()) {
        for (Element option : selectedOptions) {
            data.add(HttpConnection.KeyVal.create(el.attr("name"), option.val()));
        }
    } else {
        Element firstOption = el.selectFirst("option");
        if (firstOption != null) {
            data.add(HttpConnection.KeyVal.create(el.attr("name"), firstOption.val()));
        }
    }
}