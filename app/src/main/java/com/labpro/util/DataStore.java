package com.labpro.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class DataStore {
    private final String filePath;
    private final ObjectMapper mapper;

    public DataStore(String filePath){
        this.filePath = filePath;
        this.mapper = new ObjectMapper();
    }
    // read from file
    public <T> List<T> readList(Class<T> clazz) throws IOException {
        return mapper.readValue(new File(filePath), mapper.getTypeFactory().constructCollectionType(List.class, clazz));
    }

    // write to file
    public <T> void writeList(List<T> list) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), list);
    }
}
