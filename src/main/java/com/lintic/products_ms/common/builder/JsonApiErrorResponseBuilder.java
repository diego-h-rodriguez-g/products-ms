package com.lintic.products_ms.common.builder;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;

@Component
public class JsonApiErrorResponseBuilder {

    public Map<String, Object> buildSingleError(HttpStatus status, String title, String detail) {
        Map<String, Object> error = Map.of(
                "status", String.valueOf(status.value()),
                "title", title,
                "detail", detail
        );

        return Map.of("errors", List.of(error));
    }

    public Map<String, Object> buildMultipleErrors(List<Map<String, String>> errors) {
        return Map.of("errors", errors);
    }
}

