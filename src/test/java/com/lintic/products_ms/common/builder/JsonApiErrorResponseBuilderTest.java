package com.lintic.products_ms.common.builder;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonApiErrorResponseBuilderTest {

    private final JsonApiErrorResponseBuilder builder = new JsonApiErrorResponseBuilder();

    @Test
    void shouldReturnCorrectErrorStructureInBuildSingleError() {
        HttpStatus status = HttpStatus.NOT_FOUND;
        String title = "Resource not found";
        String detail = "The requested resource was not found";

        Map<String, Object> response = builder.buildSingleError(status, title, detail);

        assertTrue(response.containsKey("errors"));
        @SuppressWarnings("unchecked")
        Map<String, Object> error = ((List<Map<String, Object>>) response.get("errors")).get(0);
        assertEquals(String.valueOf(status.value()), error.get("status"));
        assertEquals(title, error.get("title"));
        assertEquals(detail, error.get("detail"));
    }

    @Test
    void shouldReturnCorrectErrorStructureInBuildMultipleErrors() {
        List<Map<String, String>> errors = List.of(
                Map.of(
                        "status", "400",
                        "title", "Invalid field",
                        "detail", "Name cannot be blank"
                ),
                Map.of(
                        "status", "400",
                        "title", "Invalid field",
                        "detail", "Price must be positive"
                )
        );

        Map<String, Object> response = builder.buildMultipleErrors(errors);

        assertTrue(response.containsKey("errors"));
        @SuppressWarnings("unchecked")
        List<Map<String, String>> responseErrors = (List<Map<String, String>>) response.get("errors");
        assertEquals(2, responseErrors.size());
        assertEquals("Name cannot be blank", responseErrors.get(0).get("detail"));
        assertEquals("Price must be positive", responseErrors.get(1).get("detail"));
    }
}