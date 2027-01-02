package com.khushi.lending.common;

import java.util.Map;

public record ErrorResponse(int status, String message, String path, Map<String, String> errors) {
}
