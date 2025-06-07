package com.labpro.service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import com.labpro.model.Courier;
import com.labpro.repository.CourierRepository;

public class CourierManager {
    private final CourierRepository courierRepo;

    public CourierManager() {
        this.courierRepo = RepositoryManager.getInstance().getCourierRepository();
    }

    public CourierManager(CourierRepository courierRepository) {
        this.courierRepo = courierRepository;
    }

    public boolean createCourier(Courier courier) throws IOException {
        if (!isValidCourier(courier)) return false;
        courier.setDeleted(false);
        courierRepo.addItem(courier);
        return true;
    }

    // get all couriers (bisa include deleted or not)
    public List<Courier> getAllCouriers(boolean includeDeleted) throws IOException {
        List<Courier> all = courierRepo.findAll();
        return includeDeleted ? all : all.stream()
                .filter(c -> !c.getDeleted())
                .collect(Collectors.toList());
    }

    public Courier getCourierByID(int id) {
        try {
            return courierRepo.findByID(id);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    public boolean updateCourier(Courier courier) throws IOException {
        if (!isValidCourier(courier)) return false;

        // Fix: Use proper update method instead of manual list manipulation
        try {
            courierRepo.update(courier);
            return true;
        } catch (Exception e) {
            // Fallback to manual update if update method doesn't exist
            List<Courier> all = courierRepo.findAll();
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).getID().equals(courier.getID())) {
                    all.set(i, courier);
                    courierRepo.saveAll(all);
                    return true;
                }
            }
            return false;
        }
    }

    public boolean softDeleteCourier(int id) throws IOException {
        try {
            Courier courier = courierRepo.findByID(id);
            if (courier != null) {
                courier.setDeleted(true);
                courierRepo.update(courier);
                return true;
            }
        } catch (Exception e) {
            // Fallback to manual update
            List<Courier> all = courierRepo.findAll();
            for (Courier c : all) {
                if (c.getID() == id) {
                    c.setDeleted(true);
                    courierRepo.saveAll(all);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isValidCourier(Courier courier) {
        if (courier == null) return false;
        if (courier.getCourierName() == null || courier.getCourierName().trim().length() < 3) return false;
        if (courier.getGender() == null) return false;
        return true;
    }

    public void printAllCouriers(boolean includeDeleted) throws IOException {
        List<Courier> couriers = getAllCouriers(includeDeleted);

        if (couriers.isEmpty()) {
            System.out.println("No couriers found.");
            return;
        }

        for (Courier c : couriers) {
            System.out.println("=== Courier ID: " + c.getID() + " ===");
            System.out.println("Name: " + c.getCourierName());
            System.out.println("Gender: " + c.getGender());
            System.out.println("Birth Date: " + c.getBirthDate());
            System.out.println("Photo Path: " + c.getPhoto());
            System.out.println("Deleted: " + (c.getDeleted() ? "Yes" : "No"));
            System.out.println();
        }
    }
}