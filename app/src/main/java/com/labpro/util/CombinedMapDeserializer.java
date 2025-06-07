package com.labpro.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.labpro.enums.Status;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Combined deserializer that can handle both dimension maps and status logs maps
 * by analyzing the content structure to determine the appropriate deserialization strategy.
 */
public class CombinedMapDeserializer extends JsonDeserializer<Map<String, Object>> {
    
    private final DimensionMapDeserializer dimensionDeserializer;
    private final LogsMapDeserializer logsDeserializer;
    
    public CombinedMapDeserializer() {
        this.dimensionDeserializer = new DimensionMapDeserializer();
        this.logsDeserializer = new LogsMapDeserializer();
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);
        
        // Determine the type of map based on content structure
        if (isDimensionMap(node)) {
            // Create a new parser for the dimension deserializer
            JsonParser dimensionParser = node.traverse(p.getCodec());
            dimensionParser.nextToken();
            Map<String, Double> dimensions = dimensionDeserializer.deserialize(dimensionParser, ctxt);
            return new HashMap<>(dimensions);
            
        } else if (isLogsMap(node)) {
            // Create a new parser for the logs deserializer
            JsonParser logsParser = node.traverse(p.getCodec());
            logsParser.nextToken();
            Map<Status, LocalDateTime> logs = logsDeserializer.deserialize(logsParser, ctxt);
            
            // Convert to Map<String, Object> for return
            Map<String, Object> result = new HashMap<>();
            logs.forEach((status, dateTime) -> result.put(status.toString(), dateTime));
            return result;
            
        } else {
            // Default fallback - parse as generic map
            return parseGenericMap(node);
        }
    }
    
    /**
     * Determine if this looks like a dimension map
     */
    private boolean isDimensionMap(JsonNode node) {
        if (!node.isObject()) return false;
        
        // Check for dimension-specific fields
        boolean hasLength = node.has("length");
        boolean hasWidth = node.has("width");
        boolean hasHeight = node.has("height");
        
        // If it has any dimension fields, consider it a dimension map
        if (hasLength || hasWidth || hasHeight) return true;
        
        // Check if all values are numeric (typical for dimensions)
        boolean allNumeric = true;
        for (JsonNode value : node) {
            if (!value.isNumber()) {
                allNumeric = false;
                break;
            }
        }
        
        // If it's a small object (< 5 fields) with all numeric values, likely dimensions
        return node.size() <= 4 && allNumeric;
    }
    
    /**
     * Determine if this looks like a logs map
     */
    private boolean isLogsMap(JsonNode node) {
        if (!node.isObject()) return false;
        
        // Check for logs-specific structures
        if (node.has("status")) return true;
        
        // Check if any field names match Status enum values
        for (String fieldName : (Iterable<String>) () -> node.fieldNames()) {
            if (isValidStatusName(fieldName)) return true;
        }
        
        // Check for array values that might be datetime arrays
        for (JsonNode value : node) {
            if (value.isArray() && value.size() >= 5) {
                // Check if first few elements are numbers (year, month, day, etc.)
                boolean looksLikeDateArray = true;
                for (int i = 0; i < Math.min(5, value.size()); i++) {
                    if (!value.get(i).isNumber()) {
                        looksLikeDateArray = false;
                        break;
                    }
                }
                if (looksLikeDateArray) return true;
            }
        }
        
        return false;
    }
    
    /**
     * Parse as generic string-object map
     */
    private Map<String, Object> parseGenericMap(JsonNode node) {
        Map<String, Object> result = new HashMap<>();
        
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> {
                String key = entry.getKey();
                JsonNode value = entry.getValue();
                
                if (value.isTextual()) {
                    result.put(key, value.asText());
                } else if (value.isNumber()) {
                    if (value.isInt()) {
                        result.put(key, value.asInt());
                    } else {
                        result.put(key, value.asDouble());
                    }
                } else if (value.isBoolean()) {
                    result.put(key, value.asBoolean());
                } else {
                    result.put(key, value.toString());
                }
            });
        }
        
        return result;
    }
    
    /**
     * Check if a string is a valid Status enum name
     */
    private boolean isValidStatusName(String statusName) {
        if (statusName == null || statusName.trim().isEmpty()) {
            return false;
        }
        
        try {
            Status.valueOf(statusName.trim());
            return true;
        } catch (IllegalArgumentException e) {
            try {
                Status.valueOf(statusName.trim().toUpperCase());
                return true;
            } catch (IllegalArgumentException e2) {
                return false;
            }
        }
    }
}