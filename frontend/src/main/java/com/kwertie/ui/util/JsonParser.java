package com.kwertie.ui.util;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonParser {

    private static final ObjectMapper mapper = new ObjectMapper();

    // Extracts a field from a JSON string
    public static String getField(String jsonString, String fieldName) throws Exception {
        System.out.println(jsonString);
        System.out.println(fieldName);
        JsonNode node = mapper.readTree(jsonString);
        return node.get(fieldName).asText();
    }

    public static List<String> getFieldAsList(String jsonString, String fieldName) throws Exception {
    JsonNode node = mapper.readTree(jsonString);
    JsonNode arrayNode = node.get(fieldName);

    List<String> result = new ArrayList<>();
    if (arrayNode != null && arrayNode.isArray()) {
        for (JsonNode item : arrayNode) {
            result.add(item.asText());
            System.out.println(result);       
        }
    }
    return result;
}

}