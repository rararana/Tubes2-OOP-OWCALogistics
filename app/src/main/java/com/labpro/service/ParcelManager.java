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

    public List<Parcel> getAllParcels() {
        try {
            return parcelRepo.findAll(); 
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public Parcel getParcelById(Integer id) {
        try {
            return parcelRepo.findByID(id);
        } catch (IOException e) {
            return null;
        }
    }

    public boolean addParcel(Parcel parcel) {
        try {
            parcelRepo.addItem(parcel);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean updateParcel(Parcel parcel) {
        try {
            if (parcel.getStatus().equals(ParcelStatus.Unregistered)) {
                parcelRepo.update(parcel);
                return true;
            }
            throw new UpdateParcelException();
        } catch (IOException e) {
            return false;
        }
    }

    public boolean deleteParcel(Integer id) {
        try {
            parcelRepo.delete(id);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public String getParcelStatus(Parcel parcel) {
        try {
            List<Shipment> shipments = shipmentRepo.findAll();
            for (Shipment shipment : shipments) {
                if (shipment.getParcels().contains(parcel.getID())) {
                    return shipment.getCurrStatus().toString();
                }
            }
        } catch (IOException e) {
            return "Error retrieving status";
        }
        return "Registered";  // default if no shipment found
    }

    public void printParcel(Parcel p) {
        if (p == null) {
            System.out.println("Parcel not found.");
            return;
        }

        String dimInfo = p.getDimension().entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .reduce((a, b) -> a + ", " + b)
                .orElse("No dimensions");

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
        if (parcelIDs.isEmpty()) {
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

    public List<Parcel> getParcelsbyIdList(List<Integer> idList){
        List<Parcel> parcels = new ArrayList<>();
        List<Parcel> allParcels = getAllParcels();
        for (Parcel parcel : allParcels){
            if (idList.contains(parcel.getID())){
                parcels.add(parcel);
            }
        }
        return parcels;
    }
}
