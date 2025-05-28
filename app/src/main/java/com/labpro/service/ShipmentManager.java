package com.labpro.service;

import com.labpro.model.Shipment;
import com.labpro.model.Parcel;
import com.labpro.model.SearchCriteria;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class ShipmentManager {
    private final ShipmentRepository repository;

    public ShipmentManager() {
        this.repository = new ShipmentRepository();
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

    public Shipment getShipmentByID(int id) throws IOException {
        return repository.findByID(id);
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
            boolean removed = shipment.getIDParcels().remove((Integer) parcelID);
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

                List<Integer> parcelIDs = s.getIDParcels();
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
}