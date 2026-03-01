package com.kwertie.ui.infrastructure;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Hulpklasse voor JSON-parsing.
 * Wordt gebruikt door BackendService om API-responses te lezen.
 */
public class JsonParser {

    private static final ObjectMapper mapper = new ObjectMapper();

    /** Haalt één veld uit JSON. */
    public static String getField(String jsonString, String fieldName) throws Exception {
        return mapper.readTree(jsonString).path(fieldName).asText(null);
    }

    /** Haalt een array van Strings uit JSON. */
    public static List<String> getFieldAsList(String jsonString, String fieldName) throws Exception {
        JsonNode arrayNode = mapper.readTree(jsonString).path(fieldName);
        List<String> result = new ArrayList<>();
        if (arrayNode.isArray()) {
            for (JsonNode item : arrayNode)
                result.add(item.asText());
        }
        return result;
    }
}