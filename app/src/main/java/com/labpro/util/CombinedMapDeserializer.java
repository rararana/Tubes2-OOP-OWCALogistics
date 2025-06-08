package com.labpro.util;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.labpro.enums.Status;


public class CombinedMapDeserializer extends JsonDeserializer<Map<?, ?>> {
    
    private final DimensionMapDeserializer dimensionDeserializer;
    private final LogsMapDeserializer logsDeserializer;
    
    public CombinedMapDeserializer() {
        this.dimensionDeserializer = new DimensionMapDeserializer();
        this.logsDeserializer = new LogsMapDeserializer();
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public Map<?, ?> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);
        
        if (isDimensionMap(node)) {
            JsonParser dimensionParser = node.traverse(p.getCodec());
            dimensionParser.nextToken();
            Map<String, Double> dimensions = dimensionDeserializer.deserialize(dimensionParser, ctxt);
            return new HashMap<>(dimensions);
            
        } else if (isLogsMap(node)) {
            JsonParser logsParser = node.traverse(p.getCodec());
            logsParser.nextToken();
            Map<Status, LocalDateTime> logs = logsDeserializer.deserialize(logsParser, ctxt);
            Map<Status, LocalDateTime> result = new HashMap<>();
            logs.forEach((status, dateTime) -> result.put(status, dateTime));
            return result;
            
        } else {
            return parseGenericMap(node);
        }
    }

    private boolean isDimensionMap(JsonNode node) {
        if (!node.isObject()) return false;
        
        boolean hasLength = node.has("length");
        boolean hasWidth = node.has("width");
        boolean hasHeight = node.has("height");
        
        if (hasLength || hasWidth || hasHeight) return true;
        
        boolean allNumeric = true;
        for (JsonNode value : node) {
            if (!value.isNumber()) {
                allNumeric = false;
                break;
            }
        }
        
        return node.size() <= 4 && allNumeric;
    }
    
    private boolean isLogsMap(JsonNode node) {
        if (!node.isObject()) return false;
        
        if (node.has("status")) return true;
        
        for (String fieldName : (Iterable<String>) () -> node.fieldNames()) {
            if (isValidStatusName(fieldName)) return true;
        }
        
        for (JsonNode value : node) {
            if (value.isArray() && value.size() >= 5) {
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