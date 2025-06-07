package com.labpro.repository;

import java.io.IOException;

import com.labpro.model.Shipment;

public class ShipmentRepository extends Repository<Shipment, Integer> {
    public ShipmentRepository(boolean isJson){
        super("data/shipment.json", Shipment.class, isJson);
    }

    public ShipmentRepository(String filepath, boolean isJson){
        super(filepath, Shipment.class, isJson);
    }

    @Override
    public void addItem(Shipment item) throws IOException {
        Integer lastId = getLastID();
        Integer newId = lastId + 1;
        String padded = String.format("%05d", newId);
        String newReceiptNumber = "LM".concat(padded);
        item.setReceiptNumber(newReceiptNumber);
        item.setID(newId);
        super.addItem(item);
    }
}
