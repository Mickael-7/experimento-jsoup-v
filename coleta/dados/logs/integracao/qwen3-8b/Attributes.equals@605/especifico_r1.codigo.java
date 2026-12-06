package org.jsoup.nodes;

import org.jsoup.helper.Validate;
import org.jsoup.internal.QuietAppendable;
import org.jsoup.internal.SharedConstants;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Document.OutputSettings.Syntax;
import org.jsoup.parser.ParseSettings;
import org.jspecify.annotations.Nullable;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;
import static org.jsoup.nodes.Range.AttributeRange.UntrackedAttr;

public class Attributes implements Iterable<Attribute>, Cloneable {

    // ... (rest of the class remains the same except for the equals method)

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Attributes that = (Attributes) o;
        if (size() != that.size()) return false;

        return checkAttributesEquality(this, that);
    }

    private boolean checkAttributesEquality(Attributes a, Attributes b) {
        for (int i = 0; i < a.size; i++) {
            String key = a.keys[i];
            if (a.isInternalKey(key)) continue;

            int countA = 0;
            int countB = 0;

            for (int j = 0; j < a.size; j++) {
                if (a.keys[j].equals(key) && Objects.equals(a.vals[j], a.vals[i])) {
                    countA++;
                }
            }

            for (int j = 0; j < b.size; j++) {
                if (b.keys[j].equals(key) && Objects.equals(b.vals[j], b.vals[i])) {
                    countB++;
                }
            }

            if (countA != countB) return false;
        }

        return true;
    }
}