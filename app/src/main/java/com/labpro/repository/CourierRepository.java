package com.labpro.repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.labpro.model.Courier;

public class CourierRepository extends Repository<Courier, Integer> {
    public CourierRepository(boolean isJson){
        super("data/courier.json", Courier.class, isJson); 
    }

    public CourierRepository(String filepath, boolean isJson){
        super(filepath, Courier.class, isJson);
    }

    @Override
    public void addItem(Courier item) throws IOException {
        Integer lastID = getLastID();
        Integer newID = (lastID == null) ? 1 : lastID + 1;
        item.setID(newID);
        super.addItem(item);
    }

    public List<Courier> getAllCouriers() {
        List<Courier> allCouriers = new ArrayList<>();
        try {
            allCouriers = super.findAll();
        } catch (Exception e){
            System.err.println(e.getMessage());
        }
        return allCouriers;
    }

//    @Override // soft delete for courier
//    public boolean delete(Integer id) throws IOException {
//        List<Courier> data = dataStore.readList(type);
//        for (Courier item : data) {
//            if (item.getID().equals(id)) {
//                item.setDeleted(true);
//                dataStore.writeList(data);
//                return true; // berhasil delete
//            }
//        }
//        return false; // gagal delete
//    }
}
