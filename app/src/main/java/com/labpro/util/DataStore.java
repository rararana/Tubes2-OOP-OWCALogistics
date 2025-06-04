package com.labpro.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private final String filePath;
    private final ObjectMapper mapper;

    public DataStore(String filePath){
        this.filePath = filePath;
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }
    // read from file
    public <T> ObservableList<T> readList(Class<T> clazz) throws IOException {
        List<T> list = mapper.readValue(
                new File(filePath),
                mapper.getTypeFactory().constructCollectionType(ArrayList.class, clazz)
        );
        return FXCollections.observableArrayList(list);
    }


    // write to file
    public <T> void writeList(List<T> list) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), list);
    }
}
