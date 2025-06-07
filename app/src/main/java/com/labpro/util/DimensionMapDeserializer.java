package com.labpro.util;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

public class DimensionMapDeserializer extends JsonDeserializer<Map<String, Double>> {
    
    @Override
    public Map<String, Double> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        Map<String, Double> dimensions = new HashMap<>();
        JsonNode node = p.getCodec().readTree(p);
        
        try {
            // Handle the XML structure where dimensions are nested
            if (node.isObject()) {
                // Look for length, width, height fields
                if (node.has("length")) {
                    dimensions.put("length", node.get("length").asDouble());
                }
                if (node.has("width")) {
                    dimensions.put("width", node.get("width").asDouble());
                }
                if (node.has("height")) {
                    dimensions.put("height", node.get("height").asDouble());
                }
            } else if (node.isArray() && node.size() == 3) {
                // Handle array format [length, width, height]
                dimensions.put("length", node.get(0).asDouble());
                dimensions.put("width", node.get(1).asDouble());
                dimensions.put("height", node.get(2).asDouble());
            }
            
            // If no specific structure found, try to parse as generic object
            if (dimensions.isEmpty() && node.isObject()) {
                node.fields().forEachRemaining(entry -> {
                    try {
                        dimensions.put(entry.getKey(), entry.getValue().asDouble());
                    } catch (Exception e) {
                        System.err.println("Could not parse dimension: " + entry.getKey() + " = " + entry.getValue());
                    }
                });
            }
            
        } catch (Exception e) {
            System.err.println("Error deserializing dimensions: " + e.getMessage());
            e.printStackTrace();
        }
        
        return dimensions;
    }
}