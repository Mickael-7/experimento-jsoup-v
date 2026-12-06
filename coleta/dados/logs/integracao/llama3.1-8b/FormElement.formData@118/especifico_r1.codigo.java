/**
 * Prepare to submit this form. A Connection object is created with the request set up from the form values. This
 * Connection will inherit the settings and the cookies (etc) of the connection/session used to request this Document
 * (if any), as available in {@link Document#connection()}
 * <p>You can then set up other options (like user-agent, timeout, cookies), then execute it.</p>
 *
 * @return a connection prepared from the values of this form, in the same session as the one used to request it
 * @throws IllegalArgumentException if the form's absolute action URL cannot be determined. Make sure you pass the
 * document's base URI when parsing.
 */
public Connection submit() {
    String action = hasAttr("action") ? absUrl("action") : baseUri();
    Validate.notEmpty(action, "Could not determine a form action URL for submit. Ensure you set a base URI when parsing.");
    Connection.Method method = attr("method").equalsIgnoreCase("POST") ?
            Connection.Method.POST : Connection.Method.GET;

    Document owner = ownerDocument();
    Connection connection = owner != null? owner.connection().newRequest() : Jsoup.newSession();
    return connection.url(action)
            .data(getFormData());
}

private List<Connection.KeyVal> getFormData() {
    return getFormElements().stream()
            .filter(Element::isFormSubmittable)
            .filter(el -> !el.hasAttr("disabled"))
            .map(this::getFormDataElement)
            .collect(Collectors.toList());
}

private Element getFormElements() {
    Elements formEls = select(submittable); // current form children
    linkedEls.forEach(formEls::add);
    return formEls;
}

private Connection.KeyVal getFormDataElement(Element el) {
    String name = el.attr("name");
    if (name.length() == 0) {
        return null;
    }
    String type = el.attr("type");

    if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) {
        return null;
    }

    if (el.nameIs("select")) {
        return getSelectedOptionValue(el);
    } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
        return getCheckedRadioValue(el);
    } else {
        return getInputElementValue(el);
    }
}

private Connection.KeyVal getSelectedOptionValue(Element el) {
    Elements options = el.select("option[selected]");
    if (options.isEmpty()) {
        Element option = el.selectFirst("option");
        if (option != null) {
            return HttpConnection.KeyVal.create(el.attr("name"), option.val());
        }
    } else {
        return options.get(0).val().length() > 0 ? HttpConnection.KeyVal.create(el.attr("name"), options.get(0).val()) : null;
    }
    return null;
}

private Connection.KeyVal getCheckedRadioValue(Element el) {
    if (el.hasAttr("checked")) {
        final String val = el.val().length() > 0 ? el.val() : "on";
        return HttpConnection.KeyVal.create(el.attr("name"), val);
    }
    return null;
}

private Connection.KeyVal getInputElementValue(Element el) {
    return HttpConnection.KeyVal.create(el.attr("name"), el.val());
}