package com.labpro.repository;

import java.io.IOException;

import com.labpro.model.Parcel;

public class ParcelRepository extends Repository<Parcel, Integer> {
    public ParcelRepository(boolean isJson){
        super("data/parcel.json", Parcel.class, isJson);
    }

    public ParcelRepository(String filepath, boolean isJson){
        super(filepath, Parcel.class, isJson);
    }

    @Override
    public void addItem(Parcel item) throws IOException {
        Integer lastID = getLastID();
        Integer newID = (lastID == null) ? 1 : lastID + 1;
        item.setID(newID);
        super.addItem(item);
    }
}
