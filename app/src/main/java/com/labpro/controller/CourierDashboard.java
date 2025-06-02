package com.labpro.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.Collections.ObservableList;

import com.labpro.enums.Role;
import com.labpro.enums.Status;
import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.model.User;
import com.labpro.repository.CourierRepository;
import com.labpro.service.ParcelManager;
import com.labpro.service.SessionManager;
import com.labpro.service.ShipmentManager;

public class CourierDashboard implements Dashboard{
    private final CourierRepository courierRepo = new CourierRepository();
    private final ParcelManager parcelMgr = new ParcelManager();
    private final ShipmentManager shipmentMgr = new ShipmentManager();
    private final int couriersPerPage = 8;
    private int courierId;

    public CourierDashboard(int cid){
        this.courierId = cid;
    }

    @Override
    public User getCurrentUser(){
        return SessionManager.getInstance().getCurrentUser();
    }

    public String getCurrentUserName(){
        return getCurrentUser().getUsername();
    }

    public Role getCurrentUserRole(){
        return getCurrentUser().getRole();
    }

    public List<Shipment> getShipmentsByCourierId(){
        List<Shipment> allShipments = shipmentMgr.getAllShipments();
        List<Shipment> shipments = new Arraylist<>();
        for (Shipment shipment : allShipments) {
            if (shipment.getIdc() == courierId) {
                shipments.add(shipment);
            }
        }
    }

    public List<Parcel> getParcelsByCourierId(){
        List<Shipment> allShipments = shipmentMgr.getAllShipments();
        List<Parcel> parcels = new ArrayList<>();

        for (Shipment shipment : allShipments) {
            if (shipment.getIdc() == courierId) {
                parcels.add(shipment.getParcels());
            }
        }
        return parcels;
    }

    public void handleSave(Status newStatus, int parcelId, int shipmentId) throws IOException {
        Parcel editedParcel = parcelMgr.getParcelById(parcelId);
        if (editedParcel == null) return;

        Shipment editedShipment = shipmentMgr.getShipmentByID(shipmentId);
        Status expectedNextStatus = editedShipment.getRemainingStatus().peek();
        if (expectedNextStatus != null && expectedNextStatus.equals(newStatus)) {
            editedShipment.updateCurrStatus();
        } else {
            System.out.println("Status update tidak valid. Harus sesuai urutan.");
        }
    }
}
