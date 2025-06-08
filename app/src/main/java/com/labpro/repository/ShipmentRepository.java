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
        Integer lastID = getLastID();
        Integer newID = (lastID == null) ? 1 : lastID + 1;
        String padded = String.format("%05d", newID);
        String newReceiptNumber = "LM".concat(padded);
        item.setReceiptNumber(newReceiptNumber);
        item.setID(newID);
        super.addItem(item);
    }
}
