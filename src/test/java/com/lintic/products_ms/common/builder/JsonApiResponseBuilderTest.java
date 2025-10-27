package com.lintic.products_ms.common.builder;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonApiResponseBuilderTest {

    private final JsonApiResponseBuilder builder = new JsonApiResponseBuilder();

    @Test
    void shouldReturnJsonApiSingleResponseWhenDataIsNotEmpty() {
        String type = "products";
        String id = "123";
        Map<String, Object> attributes = Map.of("name", "Test", "price", 10.0);
        Map<String, String> links = Map.of("self", "/products/123");

        Map<String, Object> response = builder.buildJsonApiSingleResponse(type, id, attributes, links);

        assertNotNull(response);
        assertTrue(response.containsKey("data"));

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.get("data");
        assertEquals(type, data.get("type"));
        assertEquals(id, data.get("id"));
        assertEquals(attributes, data.get("attributes"));
        assertEquals(links, response.get("links"));
    }

    @Test
    void shouldReturnCollectionResponseWhenDataIsNotEmpty() {
        List<Map<String, Object>> data = List.of(
                Map.of("type", "products", "id", "1", "attributes", Map.of("name", "Product 1")),
                Map.of("type", "products", "id", "2", "attributes", Map.of("name", "Product 2"))
        );
        Map<String, String> links = Map.of("self", "/products");
        Map<String, Object> meta = Map.of("total", 2);

        Map<String, Object> response = builder.buildCollectionResponse(data, links, meta);

        assertEquals(data, response.get("data"));
        assertEquals(links, response.get("links"));
        assertEquals(meta, response.get("meta"));
    }

    @Test
    void shouldReturnMetaResponseWhenMetaIsNotEmpty() {
        Map<String, Object> metaData = Map.of(
                "total", 100,
                "page", 1,
                "size", 10
        );

        Map<String, Object> response = builder.buildMetaResponse(metaData);

        assertNotNull(response);
        assertTrue(response.containsKey("meta"));
        assertEquals(metaData, response.get("meta"));
    }

    @Test
    void shouldReturnEmptyMetaObjectWhenMetaIsEmpty() {
        Map<String, Object> emptyMeta = Map.of();


        Map<String, Object> response = builder.buildMetaResponse(emptyMeta);

        assertNotNull(response);
        assertTrue(response.containsKey("meta"));
        assertTrue(((Map<?, ?>) response.get("meta")).isEmpty());
    }

    @Test
    void shouldReturnCorrectPaginationLinks() {
        String baseUrl = "http://localhost:8080/api/products";
        int page = 2;
        int size = 10;
        int totalPages = 5;

        var links = builder.buildPaginationLinks(baseUrl, page, size, totalPages);

        assertTrue(links.get("first").contains("page[number]=1"));
        assertTrue(links.get("prev").contains("page[number]=1"));
        assertTrue(links.get("self").contains("page[number]=2"));
        assertTrue(links.get("next").contains("page[number]=3"));
        assertTrue(links.get("last").contains("page[number]=5"));
    }
}