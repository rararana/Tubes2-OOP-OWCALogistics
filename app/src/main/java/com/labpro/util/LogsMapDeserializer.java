package com.labpro.util;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.labpro.enums.Status;

public class LogsMapDeserializer extends JsonDeserializer<Map<Status, LocalDateTime>> {
    
    @Override
    public Map<Status, LocalDateTime> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        Map<Status, LocalDateTime> logs = new HashMap<>();
        JsonNode node = p.getCodec().readTree(p);
        
        if (node.isObject()) {
            JsonNode statusNode = node.get("status");
            if (statusNode != null) {
                if (statusNode.isArray()) {
                    ArrayNode statusArray = (ArrayNode) statusNode;
                    for (JsonNode entry : statusArray) {
                        processStatusEntry(entry, logs);
                    }
                } else {
                    processStatusEntry(statusNode, logs);
                }
            }
        }
        
        return logs;
    }
    
    private void processStatusEntry(JsonNode statusEntry, Map<Status, LocalDateTime> logs) {
        try {
            String statusName = statusEntry.get("name").asText();
            Status status = Status.valueOf(statusName);
            
            JsonNode valueNode = statusEntry.get("value");
            if (valueNode != null && valueNode.isArray()) {
                ArrayNode valueArray = (ArrayNode) valueNode;
                if (valueArray.size() >= 5) {
                    int year = valueArray.get(0).asInt();
                    int month = valueArray.get(1).asInt();
                    int day = valueArray.get(2).asInt();
                    int hour = valueArray.get(3).asInt();
                    int minute = valueArray.get(4).asInt();
                    
                    LocalDateTime dateTime = LocalDateTime.of(year, month, day, hour, minute);
                    logs.put(status, dateTime);
                }
            }
        } catch (Exception e) {
            System.err.println("Error processing status entry: " + e.getMessage());
            e.printStackTrace();
        }
    }
}