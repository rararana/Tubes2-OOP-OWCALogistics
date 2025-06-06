package com.labpro.repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.labpro.model.Courier;

public class CourierRepository extends Repository<Courier, Integer> {
    public CourierRepository(){
        super("data/courier.json", Courier.class);
    }

    public CourierRepository(String filepath){
        super(filepath, Courier.class);
    }

    @Override
    public void addItem(Courier item) throws IOException {
        Integer lastId = getLastID();
        Integer newId = (lastId == null) ? 1 : lastId + 1;
        item.setID(newId);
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
