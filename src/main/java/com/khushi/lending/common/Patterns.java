package com.khushi.lending.common;

public final class Patterns {

    /** At least one non-whitespace character. Null passes, so PATCH fields stay optional. */
    public static final String NOT_BLANK = "(?s).*\\S.*";

    private Patterns() {
    }
}
