private static final class AttributeValue {
    final String value;
    final CaseSensitivity flag;

    AttributeValue(String value, CaseSensitivity flag) {
        this.value = value;
        this.flag = flag;
    }
}

private static final class AttributeValueWithParens extends AttributeValue {
    private final TokenQueue tq;

    AttributeValueWithParens(String value, CaseSensitivity flag, TokenQueue tq) {
        super(value, flag);
        this.tq = tq;
    }

    private static AttributeValueWithParens parse(TokenQueue tq) {
        boolean quoted = tq.matches('\'') || tq.matches('"');
        String value = quoted ? tq.chompBalancedRemainder('\'', '"') : tq.chompBalancedRemainder('(', ')');
        Validate.notEmpty(value, "Attribute value expected");
        CaseSensitivity flag = CaseSensitivity.Default;
        if (tq.matches('i')) flag = CaseSensitivity.Insensitive;
        else if (tq.matches('s')) flag = CaseSensitivity.Sensitive;
        else if (!quoted) {
            Validate.isTrue(tq.matchesWhitespace(), "Attribute flag must follow a whitespace");
            String name = tq.chomp();
            Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
        }
        return new AttributeValueWithParens(value, flag, tq);
    }

    private static AttributeValue parseEmpty(TokenQueue tq) {
        Validate.isTrue(tq.matches('\'') || tq.matches('"'), "Quoted attribute value expected");
        return new AttributeValueWithParens("", CaseSensitivity.Default, tq);
    }

    @Override
    public String value() {
        if (tq.isEmpty()) return value;
        if (tq.matches('\'') || tq.matches('"')) return value;
        return tq.chomp();
    }
}

private AttributeValue consumeAttributeValue(TokenQueue tq, boolean extendedValues) {
    final AttributeValueWithParens result = AttributeValueWithParens.parse(tq);
    if (result.tq.isEmpty()) return result;

    return result;
}