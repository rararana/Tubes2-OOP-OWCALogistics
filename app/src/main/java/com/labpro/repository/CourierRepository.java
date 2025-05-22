package com.labpro.repository;

import com.labpro.model.Courier;
import com.labpro.model.Parcel;

public class CourierRepository extends Repository<Courier, Integer> {
    public CourierRepository(){
        super("data/courier.json", Courier.class);
    }
}
