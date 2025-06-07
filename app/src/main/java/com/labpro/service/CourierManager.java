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

    public List<Courier> getAllCouriers(boolean includeDeleted) throws IOException {
        List<Courier> all = courierRepo.findAll();
        if (includeDeleted) {
            return all;
        } else {
            return all.stream()
                    .filter(c -> !c.getDeleted())
                    .collect(Collectors.toList());
        }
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

        try {
            Courier existingCourier = courierRepo.findByID(courier.getID());
            if (existingCourier == null) {
                return false;
            }

            courierRepo.update(courier);
            return true;
        } catch (Exception e) {
            // Fallback to manual update
            List<Courier> all = courierRepo.findAll();
            boolean found = false;

            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).getID().equals(courier.getID())) {
                    all.set(i, courier);
                    found = true;
                    break;
                }
            }

            if (found) {
                courierRepo.saveAll(all);
                return true;
            } else {
                return false;
            }
        }
    }

    public boolean softDeleteCourier(int id) throws IOException {
        System.out.println("DEBUG: Attempting to soft delete courier ID: " + id);

        try {
            Courier courier = courierRepo.findByID(id);
            if (courier != null) {
                System.out.println("DEBUG: Found courier, current deleted status: " + courier.getDeleted());
                courier.setDeleted(true);
                System.out.println("DEBUG: Set deleted to true, new status: " + courier.getDeleted());

                try {
                    courierRepo.update(courier);
                    System.out.println("DEBUG: Successfully updated courier via update() method");
                    return true;
                } catch (Exception updateException) {
                    System.out.println("DEBUG: update() failed, trying manual update: " + updateException.getMessage());
                    // Fallback to manual update
                    List<Courier> all = courierRepo.findAll();
                    for (int i = 0; i < all.size(); i++) {
                        if (all.get(i).getID() == id) {
                            all.get(i).setDeleted(true);
                            courierRepo.saveAll(all);
                            System.out.println("DEBUG: Manual update successful");
                            return true;
                        }
                    }
                }
            } else {
                System.out.println("DEBUG: Courier with ID " + id + " not found");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Exception in softDeleteCourier: " + e.getMessage());
            e.printStackTrace();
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