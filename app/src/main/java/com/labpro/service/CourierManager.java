package com.labpro.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.labpro.enums.ParcelStatus;
import com.labpro.model.Courier;
import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;

public class CourierManager {
    private final CourierRepository courierRepo;
    private final ParcelRepository parcelRepo;
    private final ShipmentRepository shipmentRepo;

    public CourierManager() {
        this.courierRepo = RepositoryManager.getInstance().getCourierRepository();
        this.parcelRepo = RepositoryManager.getInstance().getParcelRepository();
        this.shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();
    }

    public CourierManager(CourierRepository courierRepository) {
        this.courierRepo = courierRepository;
        this.parcelRepo = RepositoryManager.getInstance().getParcelRepository();
        this.shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();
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

    public Courier getCourierByName(String name) throws IOException {
        List<Courier> allCouriers = (List<Courier>) courierRepo.findAll();
        for (Courier courier : allCouriers) {
            if (courier.getCourierName().equalsIgnoreCase(name)) {
                return courier;
            }
        }
        return null;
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
        try {
            Courier courier = courierRepo.findByID(id);
            if (courier != null) {
                courier.setDeleted(true);

                try {
                    courierRepo.update(courier);
                    updateParcelsForDeletedCourier(id);
                    return true;
                } catch (Exception updateException) {
                    List<Courier> all = courierRepo.findAll();
                    for (int i = 0; i < all.size(); i++) {
                        if (all.get(i).getID() == id) {
                            all.get(i).setDeleted(true);
                            courierRepo.saveAll(all);
                            
                            updateParcelsForDeletedCourier(id);
                            
                            return true;
                        }
                    }
                }
            } else {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private void updateParcelsForDeletedCourier(int courierId) throws IOException {
        List<Parcel> allParcels = parcelRepo.findAll();
        List<Shipment> allShipments = shipmentRepo.findAll();

        for (Shipment s : allShipments) {
            if (s.getIdc() == courierId) {
                if (s.getCurrStatus() != null && !"Arrived".equals(s.getCurrStatus().getString())) {
                    List<Integer> parcelIDsInShipment = s.getParcels();
                    for (Integer parcelId : parcelIDsInShipment) {
                        Optional<Parcel> foundParcel = allParcels.stream()
                                .filter(p -> Objects.equals(p.getID(), parcelId))
                                .findFirst();

                        if (foundParcel.isPresent()) {
                            Parcel parcel = foundParcel.get();
                            parcel.setStatus(ParcelStatus.Unregistered);
                        }
                    }
                }
            }
        }
        parcelRepo.saveAll(allParcels);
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