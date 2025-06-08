package com.labpro.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.labpro.enums.Role;
import com.labpro.enums.Status;
import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.model.User;
import com.labpro.service.ParcelManager;
import com.labpro.service.SessionManager;
import com.labpro.service.ShipmentManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CourierDashboard implements Dashboard{
    private final ParcelManager parcelMgr = new ParcelManager();
    private final ShipmentManager shipmentMgr = new ShipmentManager();
    private final int courierId;

    public CourierDashboard(int cid){
        this.courierId = cid;
    }

    @Override
    public User getCurrentUser(){
        return SessionManager.getInstance().getCurrentUser();
    }

    public ObservableList<ShipmentSummary> getSummaryByCourierId() {
        List<ShipmentSummary> summaryRows = new ArrayList<>();
        List<Shipment> shipmentsOfCourier = getShipmentsByCourierId();
        for (Shipment shipment : shipmentsOfCourier) {
            summaryRows.add(new ShipmentSummary(shipment.getID(), shipment.getReceiverName(), shipment.getDestination(), shipment.getCurrStatus())
            );
        }
        return FXCollections.observableArrayList(summaryRows);
    }

    public List<Shipment> getShipmentsByCourierId() {
        List<Shipment> shipments = new ArrayList<>();
        try {
            List<Shipment> allShipments = shipmentMgr.getAllShipments();
            for (Shipment shipment : allShipments) {
                if (shipment.getIdc() == courierId) {
                    shipments.add(shipment);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return shipments;
    }
}
