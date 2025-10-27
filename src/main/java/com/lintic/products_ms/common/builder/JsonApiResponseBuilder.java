package com.lintic.products_ms.common.builder;

import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class JsonApiResponseBuilder {

    public Map<String, Object> buildJsonApiSingleResponse(String type, Object id, Map<String, Object> attributes, Map<String, String> links) {
        Map<String, Object> data = new HashMap<>();
        data.put("type", type);
        data.put("id", id);
        data.put("attributes", attributes);

        Map<String, Object> response = new HashMap<>();
        response.put("data", data);

        if (links != null && !links.isEmpty()) {
            response.put("links", links);
        }

        return response;
    }


    public Map<String, Object> buildCollectionResponse(List<Map<String, Object>> data, Map<String, String> links, Map<String, Object> meta) {
        Map<String, Object> response = new HashMap<>();
        response.put("data", data);

        if (links != null && !links.isEmpty()) {
            response.put("links", links);
        }

        if (meta != null && !meta.isEmpty()) {
            response.put("meta", meta);
        }

        return response;
    }

    public Map<String, Object> buildMetaResponse(Map<String, Object> meta) {
        Map<String, Object> response = new HashMap<>();
        response.put("meta", meta);
        return response;
    }

    public Map<String, String> buildPaginationLinks(String baseUrl, int page, int size, int totalPages) {
        Map<String, String> links = new HashMap<>();
        
        String firstPageUrl = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("page[number]", 1)
                .queryParam("page[size]", size)
                .build()
                .toUriString();
                
        String lastPageUrl = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("page[number]", Math.max(totalPages, 1))
                .queryParam("page[size]", size)
                .build()
                .toUriString();

        String selfPageUrl = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("page[number]", page)
                .queryParam("page[size]", size)
                .build()
                .toUriString();

        links.put("first", firstPageUrl);
        if (page > 1) {
            String prevPageUrl = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .queryParam("page[number]", page - 1)
                    .queryParam("page[size]", size)
                    .build()
                    .toUriString();
            links.put("prev", prevPageUrl);
        }

        links.put("self", selfPageUrl);
        if (page < totalPages) {
            String nextPageUrl = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .queryParam("page[number]", page + 1)
                    .queryParam("page[size]", size)
                    .build()
                    .toUriString();
            links.put("next", nextPageUrl);
        }

        links.put("last", lastPageUrl);
        return links;
    }
}
