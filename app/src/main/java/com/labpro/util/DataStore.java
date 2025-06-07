package com.labpro.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.labpro.plugin.PluginLoader;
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

    public static void readPlugins() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        PluginLoader loader = mapper.readValue(
                new File("data/setting.json"),
                PluginLoader.class
        );

        // Assign instance value to static field
        PluginLoader.setPluginPaths(loader.getPluginsInstance());
    }


    public static void writePlugins() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        // Manually wrap static field in a new instance
        PluginLoader wrapper = new PluginLoader();
        wrapper.setPluginsInstance(PluginLoader.getPluginPaths());
        mapper.writerWithDefaultPrettyPrinter().writeValue(
                new File("data/setting.json"),
                wrapper
        );
    }

}
