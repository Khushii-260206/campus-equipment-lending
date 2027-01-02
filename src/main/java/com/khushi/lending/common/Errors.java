package com.khushi.lending.common;

import java.util.Map;
import org.springframework.http.HttpStatus;

public final class Errors {

    private Errors() {
    }

    public static ApiException invalid(String field, String problem) {
        return new ApiException(HttpStatus.BAD_REQUEST, "Validation failed", Map.of(field, problem));
    }

    public static ApiException notFound(String resource, Long id) {
        return new ApiException(HttpStatus.NOT_FOUND, resource + " " + id + " not found", Map.of());
    }

    public static ApiException conflict(String field, String problem) {
        return new ApiException(HttpStatus.CONFLICT, field + " " + problem, Map.of(field, problem));
    }
}
