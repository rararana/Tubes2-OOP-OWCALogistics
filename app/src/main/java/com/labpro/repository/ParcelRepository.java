package com.labpro.repository;

import java.io.IOException;

import com.labpro.model.Parcel;

public class ParcelRepository extends Repository<Parcel, Integer> {
    public ParcelRepository(){
        super("data/parcel.json", Parcel.class);
    }

    public ParcelRepository(String filepath){
        super(filepath, Parcel.class);
    }

    @Override
    public void addItem(Parcel item) throws IOException {
        Integer lastID = getLastID();
        Integer newID = (lastID == null) ? 1 : lastID + 1;
        item.setID(newID);
        super.addItem(item);
    }
}
