/**
 * Get the data that this form submits. The returned list is a copy of the data, and changes to the contents of the
 * list will not be reflected in the DOM.
 * @return a list of key vals
 */
public List<Connection.KeyVal> formData() {
    List<Connection.KeyVal> data = new ArrayList<>();

    // iterate the form control elements and accumulate their values
    Elements formEls = elements();
    formEls.forEach(formEl -> {
        if (!formEl.tag().isFormSubmittable()) return; // contents are form listable, superset of submitable
        if (formEl.hasAttr("disabled")) return; // skip disabled form inputs
        String name = formEl.attr("name");
        if (name.isEmpty()) return;
        String type = formEl.attr("type");

        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) return; // browsers don't submit these

        if (formEl.nameIs("select")) {
            Elements options = formEl.select("option[selected]");
            boolean set = false;
            options.forEach(option -> {
                data.add(HttpConnection.KeyVal.create(name, option.val()));
                set = true;
            });
            if (!set) {
                Element option = formEl.selectFirst("option");
                if (option != null)
                    data.add(HttpConnection.KeyVal.create(name, option.val()));
            }
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            // only add checkbox or radio if they have the checked attribute
            if (formEl.hasAttr("checked")) {
                final String val = formEl.val().length() >  0 ? formEl.val() : "on";
                data.add(HttpConnection.KeyVal.create(name, val));
            }
        } else {
            data.add(HttpConnection.KeyVal.create(name, formEl.val()));
        }
    });
    return data;
}

private List<Connection.KeyVal> collectFormData(Elements formEls) {
    List<Connection.KeyVal> data = new ArrayList<>();

    formEls.forEach(formEl -> {
        if (!formEl.tag().isFormSubmittable()) return; // contents are form listable, superset of submitable
        if (formEl.hasAttr("disabled")) return; // skip disabled form inputs
        String name = formEl.attr("name");
        if (name.isEmpty()) return;
        String type = formEl.attr("type");

        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) return; // browsers don't submit these

        if (formEl.nameIs("select")) {
            Elements options = formEl.select("option[selected]");
            boolean set = false;
            options.forEach(option -> {
                data.add(HttpConnection.KeyVal.create(name, option.val()));
                set = true;
            });
            if (!set) {
                Element option = formEl.selectFirst("option");
                if (option != null)
                    data.add(HttpConnection.KeyVal.create(name, option.val()));
            }
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            // only add checkbox or radio if they have the checked attribute
            if (formEl.hasAttr("checked")) {
                final String val = formEl.val().length() >  0 ? formEl.val() : "on";
                data.add(HttpConnection.KeyVal.create(name, val));
            }
        } else {
            data.add(HttpConnection.KeyVal.create(name, formEl.val()));
        }
    });
    return data;
}

/**
 * Get the data that this form submits. The returned list is a copy of the data, and changes to the contents of the
 * list will not be reflected in the DOM.
 * @return a list of key vals
 */
public List<Connection.KeyVal> formData() {
    List<Connection.KeyVal> data = new ArrayList<>();
    Elements formEls = elements();
    data.addAll(collectFormData(formEls));
    return data;
}