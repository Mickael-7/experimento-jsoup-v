package org.jsoup.nodes;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.helper.HttpConnection;
import org.jsoup.helper.Validate;
import org.jsoup.internal.SharedConstants;
import org.jsoup.internal.StringUtil;
import org.jsoup.parser.Tag;
import org.jsoup.select.Elements;
import org.jsoup.select.Evaluator;
import org.jsoup.select.Selector;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FormElement extends Element {
    private final ArrayList<Element> linkedEls = new ArrayList<>();
    private static final Evaluator submittable = Selector.evaluatorOf(StringUtil.join(SharedConstants.FormSubmitTags, ", "));

    public FormElement(Tag tag, @Nullable String baseUri, @Nullable Attributes attributes) {
        super(tag, baseUri, attributes);
    }

    public Elements elements() {
        Elements els = select(submittable);
        for (Element linkedEl : linkedEls) {
            if (linkedEl.ownerDocument() != null && !els.contains(linkedEl)) {
                els.add(linkedEl);
            }
        }
        return els;
    }

    public FormElement addElement(Element element) {
        linkedEls.add(element);
        return this;
    }

    protected void removeChild(Node out) {
        super.removeChild(out);
        linkedEls.remove(out);
    }

    public Element empty() {
        linkedEls.removeIf(this::isDescendant);
        return super.empty();
    }

    private boolean isDescendant(Element element) {
        Element parent = element.parent();
        while (parent != null) {
            if (parent == this) return true;
            parent = parent.parent();
        }
        return false;
    }

    public Connection submit() {
        String action = hasAttr("action") ? absUrl("action") : baseUri();
        Validate.notEmpty(action, "Could not determine a form action URL for submit. Ensure you set a base URI when parsing.");
        Connection.Method method = attr("method").equalsIgnoreCase("POST") ?
                Connection.Method.POST : Connection.Method.GET;

        Document owner = ownerDocument();
        Connection connection = owner != null ? owner.connection().newRequest() : Jsoup.newSession();
        return connection.url(action)
                .data(formData())
                .method(method);
    }

    public List<Connection.KeyVal> formData() {
        ArrayList<Connection.KeyVal> data = new ArrayList<>();
        Elements formEls = elements();

        for (Element el : formEls) {
            if (isFormSubmittable(el)) {
                String name = el.attr("name");
                if (name.length() > 0) {
                    String type = el.attr("type");
                    processFormData(el, name, type, data);
                }
            }
        }
        return data;
    }

    private boolean isFormSubmittable(Element el) {
        return el.tag().isFormSubmittable() && !el.hasAttr("disabled");
    }

    private void processFormData(Element el, String name, String type, ArrayList<Connection.KeyVal> data) {
        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) {
            return;
        }

        if (el.nameIs("select")) {
            handleSelectElement(el, name, data);
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            handleCheckboxOrRadio(el, name, data);
        } else {
            handleOtherInputs(el, name, data);
        }
    }

    private void handleSelectElement(Element el, String name, ArrayList<Connection.KeyVal> data) {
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

    private void handleCheckboxOrRadio(Element el, String name, ArrayList<Connection.KeyVal> data) {
        if (el.hasAttr("checked")) {
            String val = el.val().length() > 0 ? el.val() : "on";
            data.add(HttpConnection.KeyVal.create(name, val));
        }
    }

    private void handleOtherInputs(Element el, String name, ArrayList<Connection.KeyVal> data) {
        data.add(HttpConnection.KeyVal.create(name, el.val()));
    }

    @Override
    public FormElement clone() {
        return (FormElement) super.clone();
    }
}