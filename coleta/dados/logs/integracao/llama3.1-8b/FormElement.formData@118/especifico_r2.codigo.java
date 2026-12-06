private List<Connection.KeyVal> getFormData(Elements formEls) {
    ArrayList<Connection.KeyVal> data = new ArrayList<>();

    for (Element el : formEls) {
        if (!el.tag().isFormSubmittable()) continue; // contents are form listable, superset de submitável
        if (el.hasAttr("disabled")) continue; // pula campos de formulário desabilitados
        String name = el.attr("name");
        if (name.length() == 0) continue;
        String type = el.attr("type");

        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) continue; // navegadores não submetem esses campos

        if (el.nameIs("select")) {
            Elements options = el.select("option[selected]");
            boolean set = false;
            for (Element option : options) {
                data.add(HttpConnection.KeyVal.create(name, option.val()));
                set = true;
            }
            if (!set) {
                Element option = el.selectFirst("option");
                if (option != null)
                    data.add(HttpConnection.KeyVal.create(name, option.val()));
            }
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            // apenas adicione checkbox ou radio se eles tiverem o atributo checked
            if (el.hasAttr("checked")) {
                final String val = el.val().length() > 0 ? el.val() : "on";
                data.add(HttpConnection.KeyVal.create(name, val));
            }
        } else {
            data.add(HttpConnection.KeyVal.create(name, el.val()));
        }
    }

    return data;
}

private boolean isFormSubmittable(String type) {
    return !"button".equalsIgnoreCase(type) && !"image".equalsIgnoreCase(type);
}

private List<Connection.KeyVal> extractCheckboxRadioValues(Elements formEls) {
    ArrayList<Connection.KeyVal> data = new ArrayList<>();

    for (Element el : formEls) {
        if (el.nameIs("select")) continue;
        if ("checkbox".equalsIgnoreCase(el.attr("type")) || "radio".equalsIgnoreCase(el.attr("type"))) {
            if (el.hasAttr("checked")) {
                final String val = el.val().length() > 0 ? el.val() : "on";
                data.add(HttpConnection.KeyVal.create(el.attr("name"), val));
            }
        }
    }

    return data;
}

public List<Connection.KeyVal> formData() {
    Elements formEls = select(submittable); // filhos atuais do formulário
    List<Connection.KeyVal> data = getFormData(formEls);
    data.addAll(extractCheckboxRadioValues(formEls));

    return data;
}