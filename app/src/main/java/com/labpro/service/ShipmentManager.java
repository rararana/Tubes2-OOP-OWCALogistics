package com.labpro.service;

import com.labpro.model.Shipment;
import com.labpro.model.SearchCriteria;
import java.util.*;
import java.util.stream.Collectors;

public class ShipmentManager {
    private List<Shipment> shipments = new ArrayList<>();
    private int nextId = 1;

    public Shipment addShipment(Shipment shipment) {
        shipment.setId(nextId++);
        shipments.add(shipment);
        return shipment;
    }

    public boolean removeShipmentById(int id) {
        return shipments.removeIf(s -> s.getId() == id);
    }

    public Shipment getShipmentById(int id) {
        return shipments.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Shipment> getAllShipments() {
        return new ArrayList<>(shipments);
    }

    public <T extends Shipment> List<T> searchShipments(SearchCriteria criteria, Class<T> type) {
        // filter shipments of the requested type first
        List<T> filtered = shipments.stream()
            .filter(s -> type.isInstance(s))
            .map(s -> type.cast(s))
            .collect(Collectors.toList());

        ShipmentSearcher<T> shipmentSearcher = new ShipmentSearcherImpl<>(filtered);
        return new ArrayList<>(shipmentSearcher.search(criteria));
    }

    public boolean addParcelToShipment(int shipmentId, int parcelId) {
        Shipment shipment = getShipmentById(shipmentId);
        if (shipment != null) {
            shipment.addIDParcel(parcelId);
            return true;
        }
        return false;
    }

    public boolean removeParcelFromShipment(int shipmentId, int parcelId) {
        Shipment shipment = getShipmentById(shipmentId);
        if (shipment != null) {
            return shipment.getIDParcels().remove((Integer) parcelId);
        }
        return false;
    }
}
