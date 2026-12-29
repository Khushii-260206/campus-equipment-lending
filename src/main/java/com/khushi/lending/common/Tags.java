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

    /** Normalizes a search term, rejecting a blank one. */
    public static String searchTerm(String tag) {
        if (tag.isBlank()) {
            throw Errors.badRequest("tag must not be blank");
        }
        return normalize(tag);
    }
}
