package com.labpro.repository;

import java.io.IOException;

import com.labpro.model.Shipment;

public class ShipmentRepository extends Repository<Shipment, Integer> {
    public ShipmentRepository(){
        super("app/data/shipment.json", Shipment.class);
    }

    public ShipmentRepository(String filepath){
        super(filepath, Shipment.class);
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
