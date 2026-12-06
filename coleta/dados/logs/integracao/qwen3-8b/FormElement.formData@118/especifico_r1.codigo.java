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
        addLinkedElements(els);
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
            if (!el.tag().isFormSubmittable()) continue;
            if (el.hasAttr("disabled")) continue;
            String name = el.attr("name");
            if (name.length() == 0) continue;
            String type = el.attr("type");

            if (isNonSubmitType(type)) continue;

            if (el.nameIs("select")) {
                addSelectOptions(data, name, el);
            } else if (isCheckboxOrRadio(type)) {
                addCheckboxOrRadioValue(data, name, el);
            } else {
                addStandardInputValue(data, name, el);
            }
        }
        return data;
    }

    private boolean isNonSubmitType(String type) {
        return type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image");
    }

    private boolean isCheckboxOrRadio(String type) {
        return "checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type);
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
            if (option != null)
                data.add(HttpConnection.KeyVal.create(name, option.val()));
        }
    }

    private void addCheckboxOrRadioValue(ArrayList<Connection.KeyVal> data, String name, Element el) {
        if (el.hasAttr("checked")) {
            String val = el.val().length() > 0 ? el.val() : "on";
            data.add(HttpConnection.KeyVal.create(name, val));
        }
    }

    private void addStandardInputValue(ArrayList<Connection.KeyVal> data, String name, Element el) {
        data.add(HttpConnection.KeyVal.create(name, el.val()));
    }

    private void addLinkedElements(Elements els) {
        for (Element linkedEl : linkedEls) {
            if (linkedEl.ownerDocument() != null && !els.contains(linkedEl)) {
                els.add(linkedEl);
            }
        }
    }

    @Override
    public FormElement clone() {
        return (FormElement) super.clone();
    }
}