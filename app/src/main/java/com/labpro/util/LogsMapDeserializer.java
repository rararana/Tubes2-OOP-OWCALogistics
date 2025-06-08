package com.labpro.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.labpro.enums.Status;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class LogsMapDeserializer extends JsonDeserializer<Map<Status, LocalDateTime>> {
    
    @Override
    public Map<Status, LocalDateTime> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        Map<Status, LocalDateTime> logs = new HashMap<>();
        JsonNode node = p.getCodec().readTree(p);
        
        // Handle the case where logs is an object with status elements
        if (node.isObject()) {
            JsonNode statusNode = node.get("status");
            if (statusNode != null) {
                if (statusNode.isArray()) {
                    // Multiple status entries
                    ArrayNode statusArray = (ArrayNode) statusNode;
                    for (JsonNode entry : statusArray) {
                        processStatusEntry(entry, logs);
                    }
                } else {
                    // Single status entry
                    processStatusEntry(statusNode, logs);
                }
            }
        }
        
        return logs;
    }
    
    private void processStatusEntry(JsonNode statusEntry, Map<Status, LocalDateTime> logs) {
        try {
            // Get the status name from the "name" attribute
            String statusName = statusEntry.get("name").asText();
            Status status = Status.valueOf(statusName);
            
            // Parse the LocalDateTime from the value array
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