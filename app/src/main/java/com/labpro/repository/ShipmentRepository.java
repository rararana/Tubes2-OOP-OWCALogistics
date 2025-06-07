package com.labpro.repository;

import java.io.IOException;

import com.labpro.model.Shipment;

public class ShipmentRepository extends Repository<Shipment, Integer> {
    public ShipmentRepository(){
        super("data/shipment.json", Shipment.class);
    }

    public ShipmentRepository(String filepath){
        super(filepath, Shipment.class);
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
        super.addItem(item);
    }
}
