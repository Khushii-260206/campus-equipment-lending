package com.khushi.lending.common;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class Tags {

    private Tags() {
    }

    public static String normalize(String tag) {
        return tag.strip().toLowerCase(Locale.ROOT);
    }

    public static Set<String> normalize(Collection<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        tags.forEach(tag -> result.add(normalize(tag)));
        return result;
    }

    /** Normalizes a search term, rejecting a blank or overlong one. */
    public static String searchTerm(String tag) {
        String term = normalize(tag);
        if (term.isEmpty() || term.length() > 40) {
            throw Errors.invalid("tag", "size must be between 1 and 40");
        }
        return term;
    }
}
