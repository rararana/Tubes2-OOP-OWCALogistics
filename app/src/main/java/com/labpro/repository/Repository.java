package com.labpro.repository;

import com.labpro.base.Identifiable;
import com.labpro.util.DataStore;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class Repository<T extends Identifiable<ID>, ID> {
    private final Class<T> type;
    private final DataStore dataStore;


    public Repository(String filePath, Class<T> type) {
        this.dataStore = new DataStore(filePath);
        this.type = type;
    }

    public void add(T item) throws IOException {
        List<T> data = dataStore.readList(type);
        data.add(item);
        dataStore.writeList(data);
    }

    public void update(T item) throws IOException {
        List<T> list = dataStore.readList(type);
        List<T> updated = list.stream()
                .map(existing -> existing.getID().equals(item.getID()) ? item : existing)
                .collect(Collectors.toList());
        dataStore.writeList(updated);
    }

    public T findByID(ID id) throws IOException {
        List<T> list = dataStore.readList(type);
        return list.stream()
                .filter(item -> item.getID().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<T> findAll() throws IOException {
        return dataStore.readList(type);
    }

    public void delete(ID id) throws IOException {
        List<T> list = dataStore.readList(type);
        List<T> updated  = list.stream()
                .filter(item -> item.getID().equals(id))
                .collect(Collectors.toList());
        dataStore.writeList(updated);
    }
}
