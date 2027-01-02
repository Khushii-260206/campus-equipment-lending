package com.khushi.lending.common;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages,
        boolean first, boolean last) {

    public static <E, T> PageResponse<T> from(Page<E> found, Function<E, T> mapper) {
        boolean empty = found.getTotalElements() == 0;
        return new PageResponse<>(found.getContent().stream().map(mapper).toList(), found.getNumber(),
                found.getSize(), found.getTotalElements(), found.getTotalPages(),
                empty || found.isFirst(), empty || found.isLast());
    }
}
