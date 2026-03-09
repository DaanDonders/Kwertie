package com.kwertie.ui.infrastructure;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kwertie.api.dto.ApiResponse;

/**
 * JsonParser
 *
 * Hulpklasse voor JSON-parsing.
 * Wordt gebruikt door BackendService om API-responses te lezen.
 */
public class JsonParser {

    private static final ObjectMapper mapper = new ObjectMapper();

    // Parse JSON naar ApiResponse<T>
    public static <T> ApiResponse<T> parse(String json, TypeReference<ApiResponse<T>> typeRef) throws Exception {
        return mapper.readValue(json, typeRef);
    }

    // Serialize object naar JSON string
    public static String toJson(Object obj) throws Exception {
        return mapper.writeValueAsString(obj);
    }
}