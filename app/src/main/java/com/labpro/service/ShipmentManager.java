package com.labpro.service;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import com.labpro.model.SearchCriteria;
import com.labpro.model.Shipment;
import com.labpro.repository.ShipmentRepository;

public class ShipmentManager {
    private final ShipmentRepository repository;

    public ShipmentManager() {
        this.repository = RepositoryManager.getInstance().getShipmentRepository();
    }

    public ShipmentManager(ShipmentRepository repository) {
        this.repository = repository;
    }

    public Shipment addShipment(Shipment shipment) throws IOException {
        if (shipment == null) {
            throw new IllegalArgumentException("Shipment cannot be null");
        }
        repository.addItem(shipment);
        return shipment;
    }

    public boolean removeShipmentByID(int id) throws IOException {
        Shipment shipment = repository.findByID(id);
        if (shipment != null) {
            return repository.delete(id);
        }
        return false;
    }

    public Shipment getShipmentByID(int id) {
        try {
            return repository.findByID(id);
        } catch (Exception e) {
            return null;
        }
    }

    public List<Shipment> getAllShipments() throws IOException {
        List<Shipment> shipments = repository.findAll();
        if (shipments != null) {
            return shipments;
        } else {
            List<Shipment> shipments1 = new java.util.ArrayList<>();
            return shipments1;
        }
    }

    public List<Shipment> searchShipments(SearchCriteria criteria) throws IOException {
        if (criteria == null) {
            return getAllShipments();
        }

        List<Shipment> shipments = repository.findAll();
        if (shipments == null || shipments.isEmpty()) {
            List<Shipment> shipments1 = new java.util.ArrayList<>();
            return shipments1;
        }

        ShipmentSearcher<Shipment> shipmentSearcher = new ShipmentSearcherImpl<>(shipments);
        Collection<? extends Shipment> results = shipmentSearcher.search(criteria);
        if (results != null) {
            return results.stream().collect(Collectors.toList());
        } else {
            List<Shipment> shipments1 = new java.util.ArrayList<>();
            return shipments1;
        }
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
        if (shipment != null && shipment.getParcels() != null) {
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
                if (parcelIDs == null || parcelIDs.isEmpty()) {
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
        if (shipment == null) return false;

        try {
            // Check if shipment exists before attempting update
            Shipment existing = repository.findByID(shipment.getID());
            if (existing == null) return false;

            // Proceed with update
            repository.update(shipment);
            return true;

        } catch (Exception e) {
            // Fallback manual update
            try {
                List<Shipment> all = repository.findAll();
                for (int i = 0; i < all.size(); i++) {
                    if (all.get(i).getID().equals(shipment.getID())) {
                        all.set(i, shipment);
                        repository.saveAll(all);
                        return true;
                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        return false;
    }
}