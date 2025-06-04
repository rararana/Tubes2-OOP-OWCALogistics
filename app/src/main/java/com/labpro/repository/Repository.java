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


    public Repository(String filePath, Class<T> type) {
        assert filePath != null;
        assert type != null;
        this.dataStore = new DataStore(filePath);
        System.out.println("Loading courier data from: " + new File("data/couriers.json").getAbsolutePath());
        this.type = type;
    }

    public void addItem(T item) throws IOException {
        assert item != null : "File path must not be null";
        ObservableList<T> data = dataStore.readList(type);
        data.add(item);
        dataStore.writeList(data);
    }

    public void update(T item) throws IOException {
        assert item != null : "Item must not be null";
        assert item.getID() != null : "Item id must not be null";
        List<T> list = dataStore.readList(type);
        List<T> updated = list.stream()
                .map(existing -> existing.getID().equals(item.getID()) ? item : existing)
                .collect(Collectors.toList());
        dataStore.writeList(updated);
    }

    public T findByID(ID id) throws IOException {
        assert id != null : "Id must not be null";
        List<T> list = dataStore.readList(type);
        return list.stream()
                .filter(item -> item.getID().equals(id))
                .findFirst()
                .orElse(null);
    }

    public ObservableList<T> findAll() throws IOException {
        try {
            return dataStore.readList(type);
        } catch (IOException e) {
            System.out.println("Error in reading file " + e);
            return FXCollections.observableArrayList();
        }
    }

    public boolean delete(ID id) throws IOException {
        assert id != null : "Id must not be null";
        List<T> data = dataStore.readList(type);
        List<T> updated = data.stream()
                .filter(item -> !item.getID().equals(id))
                .collect(Collectors.toList());
        boolean deleted = updated.size() != data.size();
        if (deleted) {
            dataStore.writeList(updated);
        }
        return deleted;
    }

    public void saveAll(List <T> list) throws IOException {
        dataStore.writeList(list);
    }

    public ID getLastID() {
        try {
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
        } catch (IOException e) {
            return null;
        }
    }
}
