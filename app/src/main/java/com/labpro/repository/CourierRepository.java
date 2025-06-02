package com.labpro.repository;

import java.io.IOException;
import java.util.List;

import com.labpro.model.Courier;

import com.labpro.model.Courier;

public class CourierRepository extends Repository<Courier, Integer> {
    public CourierRepository() {
        super("app/data/courier.json", Courier.class);
    }

    @Override
    public void addItem(Courier item) throws IOException {
        Integer lastId = getLastID();
        Integer newId = lastId + 1;
        item.setID(newId);
        super.addItem(item);
    }

    public List<Courier> getAllCouriers() throws IOException {
        return super.findAll();
    }
}
