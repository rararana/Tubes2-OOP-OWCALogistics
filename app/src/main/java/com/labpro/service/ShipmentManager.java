package com.labpro.service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import com.labpro.model.SearchCriteria;
import com.labpro.model.Shipment;
import com.labpro.repository.ShipmentRepository;

public class ShipmentManager {
    private final ShipmentRepository repository;

    public ShipmentManager() {
        this.repository = RepositoryManager.getCurrentInstance().getShipmentRepository();
    }

    public ShipmentManager(ShipmentRepository repository) {
        this.repository = repository;
    }

    public Shipment addShipment(Shipment shipment) throws IOException {
        repository.addItem(shipment);
        return shipment;
    }

    public boolean removeShipmentByID(int id) throws IOException {
        Shipment shipment = repository.findByID(id);
        if (shipment != null) {
            repository.delete(id);
            return true;
        }
        return false;
    }

    public Shipment getShipmentByID(int id) {
        Shipment s = null;
        try {
            s = repository.findByID(id); 
        } catch (Exception e) {
        }
        return s;
    }

    public List<Shipment> getAllShipments() throws IOException {
        return repository.findAll();
    }

    public List<Shipment> searchShipments(SearchCriteria criteria) throws IOException {
        List<Shipment> shipments = repository.findAll();

        ShipmentSearcher<Shipment> shipmentSearcher = new ShipmentSearcherImpl<>(shipments);
        return shipmentSearcher.search(criteria).stream().collect(Collectors.toList());
    }

    public boolean addParcelToShipment(int shipmentID, int parcelID) throws IOException {
        Shipment shipment = getShipmentByID(shipmentID);
        if (shipment != null) {
            shipment.addIDParcel(parcelID);
            repository.update(shipment);
            return true;
        }
        return false;
    }

    public boolean removeParcelFromShipment(int shipmentID, int parcelID) throws IOException {
        Shipment shipment = getShipmentByID(shipmentID);
        if (shipment != null) {
            boolean removed = shipment.getParcels().remove((Integer) parcelID);
            if (removed) {
                repository.update(shipment);
            }
            return removed;
        }
        return false;
    }

    public void printAllShipmentsWithParcels(ParcelManager parcelManager) {
        try {
            List<Shipment> shipments = getAllShipments();
            if (shipments.isEmpty()) {
                System.out.println("No shipments found.");
                return;
            }

            for (Shipment s : shipments) {
                System.out.println("=== Shipment ID: " + s.getID() + " ===");
                System.out.println("Status: " + s.getCurrStatus());
                System.out.println("Destination: " + s.getDestination());
                System.out.println("Parcels:");

                List<Integer> parcelIDs = s.getParcels();
                if (parcelIDs.isEmpty()) {
                    System.out.println("- No parcels assigned");
                } else {
                    parcelManager.printParcelsForShipment(parcelIDs);
                }
                System.out.println();
            }
        } catch (IOException e) {
            System.out.println("Error retrieving shipments: " + e.getMessage());
        }
    }

    public boolean updateShipment(Shipment shipment) {
        try {
            List<Shipment> all = repository.findAll();
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).getID().equals(shipment.getID())) {
                    all.set(i, shipment);
                    repository.saveAll(all);
                    return true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
}