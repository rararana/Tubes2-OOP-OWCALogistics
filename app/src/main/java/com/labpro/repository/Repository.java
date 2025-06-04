package com.labpro.repository;

import com.labpro.base.Identifiable;
import com.labpro.util.DataStore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Repository<T extends Identifiable<ID>, ID> {
    protected final Class<T> type;
    protected final DataStore dataStore;


    public Repository(String filePath, Class<T> type) {
        this.dataStore = new DataStore(filePath);
        this.type = type;
    }

    public void addItem(T item) throws IOException {
        List<T> data = dataStore.readList(type);
        data.add(item);
        dataStore.writeList(data);
    }

    public void update(T item) throws IOException {
        List<T> list = dataStore.readList(type);
        List<T> updated = list.stream()
                .map(existing -> existing.getId().equals(item.getId()) ? item : existing)
                .collect(Collectors.toList());
        dataStore.writeList(updated);
    }

    public T findByID(ID id) throws IOException {
        List<T> list = dataStore.readList(type);
        return list.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<T> findAll() throws IOException {
        return dataStore.readList(type);
    }

    public void delete(ID id) throws IOException {
        List<T> list = dataStore.readList(type);
        List<T> updated  = list.stream()
                .filter(item -> item.getId().equals(id))
                .collect(Collectors.toList());
        dataStore.writeList(updated);
    }

    public ID getLastID() throws IOException {
        ArrayList<T> list = dataStore.readList(type);
        return list.get(list.size()-1).getId();
    }
}
