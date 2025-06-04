package com.labpro.repository;

import com.labpro.model.Courier;
import com.labpro.model.Parcel;

import java.io.IOException;

public class ParcelRepository extends Repository<Parcel, Integer> {
    public ParcelRepository(){
        super("app/data/parcel.json", Parcel.class);
    }

    @Override
    public void addItem(Parcel item) throws IOException {
        Integer lastId = getLastID();
        Integer newId = lastId + 1;
        item.setId(newId);
        super.addItem(item);
    }
}
