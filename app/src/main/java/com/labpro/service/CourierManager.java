package com.labpro.service;

import java.io.IOException;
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

    public boolean createCourier(Courier courier) throws IOException {
        if (!isValidCourier(courier)) return false;
        courier.setDeleted(false);
        courierRepo.addItem(courier);
        return true;
    }

    public List<Courier> getAllCouriers(boolean includeDeleted) throws IOException {
        List<Courier> all = courierRepo.findAll();
        return includeDeleted ? all : all.stream()
                .filter(c -> !c.getDeleted())
                .collect(Collectors.toList());
    }

    public Courier getCourierByID(int id) {
        Courier c = new Courier();
        try {
            c = courierRepo.findByID(id);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        return c;
    }

    public boolean updateCourier(Courier courier) throws IOException {
        if (!isValidCourier(courier)) return false;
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

    public boolean softDeleteCourier(int id) throws IOException {
        List<Courier> allCouriers = courierRepo.findAll();
        Courier courierToDelete = null;

        for (Courier c : allCouriers) {
            if (c.getID() == id) {
                courierToDelete = c;
                break;
            }
        }

        if (courierToDelete != null) {
            courierToDelete.setDeleted(true);
            courierRepo.saveAll(allCouriers);

            List<Parcel> allParcels = parcelRepo.findAll();
            List<Shipment> allShipments = shipmentRepo.findAll();

            for (Shipment s : allShipments) {
                if (s.getIdc() == id) {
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
            return true;
        }
        return false;
    }

    private boolean isValidCourier(Courier courier) {
        if (courier.getCourierName() == null || courier.getCourierName().length() < 3) return false;
        return courier.getGender() != null;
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
