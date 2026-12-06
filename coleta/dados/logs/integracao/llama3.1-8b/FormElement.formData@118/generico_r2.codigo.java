public List<Connection.KeyVal> formData() {
    List<Connection.KeyVal> data = new ArrayList<>();

    // iterate the form control elements and accumulate their values
    Elements formEls = elements();
    for (Element el: formEls) {
        if (!el.tag().isFormSubmittable()) continue; // contents are form listable, superset of submitable
        if (el.hasAttr("disabled")) continue; // skip disabled form inputs
        String name = el.attr("name");
        if (name.length() == 0) continue;
        String type = el.attr("type");

        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) continue; // browsers don't submit these

        if (el.nameIs("select")) {
            populateFormDataFromSelect(data, el);
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            populateFormDataFromCheckboxOrRadio(data, el);
        } else {
            populateFormDataFromInput(data, el);
        }
    }
    return data;
}

private void populateFormDataFromSelect(List<Connection.KeyVal> data, Element el) {
    Elements options = el.select("option[selected]");
    boolean set = false;
    for (Element option: options) {
        data.add(HttpConnection.KeyVal.create(el.attr("name"), option.val()));
        set = true;
    }
    if (!set) {
        Element option = el.selectFirst("option");
        if (option != null)
            data.add(HttpConnection.KeyVal.create(el.attr("name"), option.val()));
    }
}

private void populateFormDataFromCheckboxOrRadio(List<Connection.KeyVal> data, Element el) {
    // only add checkbox or radio if they have the checked attribute
    if (el.hasAttr("checked")) {
        final String val = el.val().length() >  0 ? el.val() : "on";
        data.add(HttpConnection.KeyVal.create(el.attr("name"), val));
    }
}

private void populateFormDataFromInput(List<Connection.KeyVal> data, Element el) {
    data.add(HttpConnection.KeyVal.create(el.attr("name"), el.val()));
}