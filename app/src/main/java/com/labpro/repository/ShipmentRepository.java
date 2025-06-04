package com.labpro.repository;

import com.labpro.model.Shipment;

import java.io.IOException;

public class ShipmentRepository extends Repository<Shipment, Integer> {
    public ShipmentRepository(){
        super("app/data/shipment.json", Shipment.class);
    }

    @Override
    public void addItem(Shipment item) throws IOException {
        Integer lastId = getLastID();
        Integer newId = lastId + 1;
        item.setId(newId);
        super.addItem(item);
    }
}
