package com.labpro.repository;

import com.labpro.model.Courier;
import com.labpro.model.Parcel;

import java.io.IOException;

public class CourierRepository extends Repository<Courier, Integer> {
    public CourierRepository(){
        super("app/data/courier.json", Courier.class);
    }

    @Override
    public void addItem(Courier item) throws IOException {
        Integer lastId = getLastID();
        Integer newId = lastId + 1;
        item.setId(newId);
        super.addItem(item);
    }
}
