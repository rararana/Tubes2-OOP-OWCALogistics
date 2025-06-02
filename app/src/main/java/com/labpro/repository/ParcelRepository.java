package com.labpro.repository;

import com.labpro.model.Parcel;

import java.io.IOException;

public class ParcelRepository extends Repository<Parcel, Integer> {
    public ParcelRepository(){
        super("app/data/parcel.json", Parcel.class);
    }

    @Override
    public void addItem(Parcel item) throws IOException {
        Integer lastID = getLastID();
        Integer newID = lastID + 1;
        item.setID(newID);
        super.addItem(item);
    }
}
