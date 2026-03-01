package com.kwertie.ui.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kwertie.api.dto.ApiResponse;

/**
 * Hulpklasse voor JSON-parsing.
 * Wordt gebruikt door BackendService om API-responses te lezen.
 */
public class JsonParser {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Zet een JSON-string om naar een ApiResponse van het opgegeven type.
     * Voorbeeld gebruik:
     * ApiResponse<WordListResponse> resp = JsonParser.parse(responseJson,
     * WordListResponse.class);
     */
    public static <T> ApiResponse<T> parse(String json, Class<T> dataClass) throws Exception {
        return mapper.readValue(
                json,
                mapper.getTypeFactory().constructParametricType(ApiResponse.class, dataClass));
    }

    /** Serialize any object to JSON string */
    public static String toJson(Object obj) throws Exception {
        return mapper.writeValueAsString(obj);
    }
}