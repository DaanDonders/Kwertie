package com.kwertie.ui.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonParser {

    private static final ObjectMapper mapper = new ObjectMapper();

    // Extracts a field from a JSON string
    public static String getField(String jsonString, String fieldName) throws Exception {
        JsonNode node = mapper.readTree(jsonString);
        return node.get(fieldName).asText();
    }
}