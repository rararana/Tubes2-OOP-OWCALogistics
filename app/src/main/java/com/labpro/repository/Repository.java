package com.labpro.repository;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import com.labpro.base.Identifiable;
import com.labpro.util.DataStore;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Repository<T extends Identifiable<ID>, ID> {
    protected final Class<T> type;
    protected final DataStore dataStore;
    boolean isJson;

    public Repository(String filePath, Class<T> type, boolean isJson) {
        assert filePath != null;
        assert type != null;
        this.dataStore = new DataStore(filePath);
        System.out.println("Loading data from: " + new File(filePath).getAbsolutePath());
        this.type = type;
        this.isJson = isJson;
    }

    public void addItem(T item) throws IOException {
        assert item != null : "Item must not be null";
        if (isJson) {
            ObservableList<T> data = dataStore.readList(type);
            data.add(item);
            dataStore.writeList(data);
        } else {
            ObservableList<T> data = dataStore.readListXml(type);
            data.add(item);
            dataStore.writeListXml(data);
        }
    }

    public void update(T item) throws IOException {
        assert item != null : "Item must not be null";
        assert item.getID() != null : "Item id must not be null";
        if (isJson){
            List<T> list = dataStore.readList(type);
            List<T> updated = list.stream()
                    .map(existing -> existing.getID().equals(item.getID()) ? item : existing)
                    .collect(Collectors.toList());
            dataStore.writeList(updated);
        } else {
            List<T> list = dataStore.readListXml(type);
            List<T> updated = list.stream()
                    .map(existing -> existing.getID().equals(item.getID()) ? item : existing)
                    .collect(Collectors.toList());
            dataStore.writeListXml(updated);
        }
    }

    public T findByID(ID id) throws IOException {
        assert id != null : "Id must not be null";
        if (isJson){
            List<T> list = dataStore.readList(type);
            return list.stream()
                    .filter(item -> item.getID().equals(id))
                    .findFirst()
                    .orElse(null);
        } else {
            List<T> list = dataStore.readListXml(type);
            return list.stream()
                    .filter(item -> item.getID().equals(id))
                    .findFirst()
                    .orElse(null);
        }
    }

    public ObservableList<T> findAll() throws IOException {
        try {
            if (isJson){
                return dataStore.readList(type);
            } else {
                return dataStore.readListXml(type);
            }
        } catch (IOException e) {
            System.out.println("Error in reading file " + e);
            return FXCollections.observableArrayList();
        }
    }

    public boolean delete(ID id) throws IOException {
        assert id != null : "Id must not be null";
        if (isJson){
            List<T> data = dataStore.readList(type);  // Fixed: use readList for JSON
            List<T> updated = data.stream()
                    .filter(item -> !item.getID().equals(id))
                    .collect(Collectors.toList());
            boolean deleted = updated.size() != data.size();
            if (deleted) {
                dataStore.writeList(updated);  // Fixed: use writeList for JSON
            }
            return deleted;
        } else {
            List<T> data = dataStore.readListXml(type);
            List<T> updated = data.stream()
                    .filter(item -> !item.getID().equals(id))
                    .collect(Collectors.toList());
            boolean deleted = updated.size() != data.size();
            if (deleted) {
                dataStore.writeListXml(updated);
            }
            return deleted;
        }
    }

    public void saveAll(List <T> list) throws IOException {
        if (isJson){
            dataStore.writeList(list);
        } else {
            dataStore.writeListXml(list);
        }
    }

    public ID getLastID() {
        try {
            if (isJson){
                ObservableList<T> list = dataStore.readList(type);
                if (list.isEmpty()) return null;
                ID maxId = list.stream()
                        .max((a, b) -> {
                            return ((Comparable<ID>) a.getID()).compareTo(b.getID());
                        })
                        .get()
                        .getID();
                assert maxId != null : "Max id must not be null";
                return maxId;
            } else {
                ObservableList<T> list = dataStore.readListXml(type);
                if (list.isEmpty()) return null;
                ID maxId = list.stream()
                        .max((a, b) -> {
                            return ((Comparable<ID>) a.getID()).compareTo(b.getID());
                        })
                        .get()
                        .getID();
                assert maxId != null : "Max id must not be null";
                return maxId;
            }
            
        } catch (IOException e) {
            return null;
        }
    }
}