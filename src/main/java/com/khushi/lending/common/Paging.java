package com.khushi.lending.common;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class Paging {

    private Paging() {
    }

    public static Pageable byId(int page, int size) {
        // The database offset is an int, so a larger one cannot be queried.
        if ((long) page * size > Integer.MAX_VALUE) {
            throw Errors.invalid("page", "is too large");
        }
        return PageRequest.of(page, size, Sort.by("id"));
    }
}
