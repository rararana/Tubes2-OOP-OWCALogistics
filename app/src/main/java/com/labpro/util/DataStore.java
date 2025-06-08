package com.labpro.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.labpro.plugin.PluginLoader;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.dataformat.xml.JacksonXmlAnnotationIntrospector;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.deser.FromXmlParser;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.labpro.model.Shipment;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.fasterxml.jackson.dataformat.xml.JacksonXmlModule;

public class DataStore {
    private final String filePath;
    private final ObjectMapper jsonMapper;
    private final XmlMapper xmlMapper;

    public DataStore(String filePath){
        this.filePath = filePath;
        this.jsonMapper = new ObjectMapper();
        this.jsonMapper.registerModule(new JavaTimeModule());
        this.xmlMapper = new XmlMapper();
        xmlMapper.registerModule(new JavaTimeModule());
        xmlMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        // Configure XML mapper to handle your specific XML structure
        xmlMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
        xmlMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS, true);
        xmlMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        // Register custom deserializers
        com.fasterxml.jackson.databind.module.SimpleModule module = new com.fasterxml.jackson.databind.module.SimpleModule();
        module.addDeserializer(java.util.Map.class, new CombinedMapDeserializer());
        xmlMapper.registerModule(module);
    }

    // JSON
    // read from file
    public <T> ObservableList<T> readList(Class<T> clazz) throws IOException {
        List<T> list = jsonMapper.readValue(
                new File(filePath),
                jsonMapper.getTypeFactory().constructCollectionType(ArrayList.class, clazz)
        );
        return FXCollections.observableArrayList(list);
    }


    // write to file
    public <T> void writeList(List<T> list) throws IOException {
        jsonMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), list);
    }

    // XML
    // read from file
    public <T> ObservableList<T> readListXml(Class<T> clazz) throws IOException {
        List<T> list = xmlMapper.readValue(
                new File(filePath),
                xmlMapper.getTypeFactory().constructCollectionType(ArrayList.class, clazz)
        );
        return FXCollections.observableArrayList(list);
    }

    // write to file
    public <T> void writeListXml(List<T> list) throws IOException {
        xmlMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), list);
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
