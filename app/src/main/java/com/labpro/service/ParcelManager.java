package com.labpro.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.labpro.base.UpdateParcelException;
import com.labpro.enums.ParcelStatus;
import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;

public class ParcelManager {
    private final ParcelRepository parcelRepo;
    private final ShipmentRepository shipmentRepo;

    public ParcelManager() {
        this.parcelRepo = RepositoryManager.getInstance().getParcelRepository();
        this.shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();
    }

    // Add constructor for testing
    public ParcelManager(ParcelRepository parcelRepository, ShipmentRepository shipmentRepository) {
        this.parcelRepo = parcelRepository;
        this.shipmentRepo = shipmentRepository;
    }

    public List<Parcel> getAllParcels() {
        try {
            List<Parcel> parcels = parcelRepo.findAll();
            return parcels != null ? parcels : new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public Parcel getParcelById(Integer id) {
        if (id == null) return null;
        try {
            return parcelRepo.findByID(id);
        } catch (IOException e) {
            return null;
        }
    }

    // Fix: Return String instead of boolean to match test expectations
    public boolean addParcel(Parcel parcel) {
        if (parcel == null) return false;

        try {
            parcelRepo.addItem(parcel);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // Keep boolean version for backward compatibility
    public boolean addParcelBoolean(Parcel parcel) {
        try {
            parcelRepo.addItem(parcel);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean updateParcel(Parcel parcel) throws UpdateParcelException {
        if (parcel == null) return false;

        try {
            if (isParcelRegisteredToShipment(parcel.getID())) {
                throw new UpdateParcelException();
            }

            parcelRepo.update(parcel);
            return true;
        } catch (UpdateParcelException e) {
            throw e;
        } catch (IOException e) {
            return false;
        }
    }

    // Helper method to check if parcel is registered to any shipment
    private boolean isParcelRegisteredToShipment(Integer parcelId) {
        try {
            List<Shipment> shipments = shipmentRepo.findAll();
            for (Shipment shipment : shipments) {
                if (shipment.getParcels() != null && shipment.getParcels().contains(parcelId)) {
                    return true;
                }
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }

    public boolean deleteParcel(Integer id) {
        if (id == null) return false;

        try {
            parcelRepo.delete(id);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // Keep boolean version for backward compatibility
    public boolean deleteParcelBoolean(Integer id) {
        try {
            parcelRepo.delete(id);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public String getParcelStatus(Parcel parcel) {
        if (parcel == null) return "Error: Parcel is null";

        try {
            List<Shipment> shipments = shipmentRepo.findAll();
            for (Shipment shipment : shipments) {
                if (shipment.getParcels() != null && shipment.getParcels().contains(parcel.getID())) {
                    return shipment.getCurrStatus() != null ? shipment.getCurrStatus().toString() : "Unknown";
                }
            }
        } catch (IOException e) {
            return "Error retrieving status";
        }
        return "Unregistered";  // Fix: Return "Unregistered" instead of "Registered" for parcels not in shipments
    }

    public void printParcel(Parcel p) {
        if (p == null) {
            System.out.println("Parcel not found.");
            return;
        }

        String dimInfo = "";
        if (p.getDimension() != null && !p.getDimension().isEmpty()) {
            dimInfo = p.getDimension().entrySet().stream()
                    .map(entry -> entry.getKey() + "=" + entry.getValue())
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("No dimensions");
        } else {
            dimInfo = "No dimensions";
        }

        String status = getParcelStatus(p);

        System.out.println(String.format(
                "Parcel ID: %d, Type: %s, Dimensions: {%s}, Weight: %.2f g, Status: %s",
                p.getID(), p.getType(), dimInfo, p.getWeight(), status));
    }

    public void printAllParcels() {
        List<Parcel> parcels = getAllParcels();
        if (parcels.isEmpty()) {
            System.out.println("No parcels found.");
            return;
        }
        for (Parcel p : parcels) {
            printParcel(p);
        }
    }

    public void printParcelsForShipment(List<Integer> parcelIDs) {
        if (parcelIDs == null || parcelIDs.isEmpty()) {
            System.out.println("- No parcels assigned");
            return;
        }

        for (Integer pid : parcelIDs) {
            Parcel p = getParcelById(pid);
            if (p != null) {
                printParcel(p);
            } else {
                System.out.println("- Parcel ID " + pid + " not found.");
            }
        }
    }

    public List<Parcel> getParcelsbyIdList(List<Integer> idList) {
        List<Parcel> parcels = new ArrayList<>();
        if (idList == null || idList.isEmpty()) {
            return parcels;
        }

        List<Parcel> allParcels = getAllParcels();
        for (Parcel parcel : allParcels) {
            if (parcel != null && idList.contains(parcel.getID())) {
                parcels.add(parcel);
            }
        }
        return parcels;
    }
}