package com.labpro.repository;

import com.labpro.model.Parcel;
import com.labpro.model.Shipment;

public class ShipmentRepository extends Repository<Shipment, Integer> {
    public ShipmentRepository(){
        super("data/shipment.json", Shipment.class);
    }
}
