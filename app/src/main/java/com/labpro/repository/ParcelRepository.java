package com.labpro.repository;

import com.labpro.model.Parcel;

public class ParcelRepository extends Repository<Parcel, Integer> {
    public ParcelRepository(){
        super("data/parcel.json", Parcel.class);
    }
}
