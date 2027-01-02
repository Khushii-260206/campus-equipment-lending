package com.khushi.lending.common;

import java.util.Map;
import org.springframework.http.HttpStatus;

/** A failure the API reports to the client. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, String> errors;

    ApiException(HttpStatus status, String message, Map<String, String> errors) {
        super(message);
        this.status = status;
        this.errors = errors;
    }

    HttpStatus status() {
        return status;
    }

    Map<String, String> errors() {
        return errors;
    }
}
