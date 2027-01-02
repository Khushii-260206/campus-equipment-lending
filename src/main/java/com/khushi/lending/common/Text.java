package com.khushi.lending.common;

import java.util.List;

/** Trims request values before they are validated. Null stays null. */
public final class Text {

    private Text() {
    }

    public static String strip(String value) {
        return value == null ? null : value.strip();
    }

    public static List<String> strip(List<String> values) {
        return values == null ? null : values.stream().map(Text::strip).toList();
    }
}
