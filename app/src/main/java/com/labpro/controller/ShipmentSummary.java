package com.labpro.controller;

public class ShipmentSummary {
    private int id;
    private String receiverName;
    private String destination;
    private String status;

    public ShipmentSummary(int id, String receiverName, String destination, String status) {
        this.id = id;
        this.receiverName = receiverName;
        this.destination = destination;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getDestination() {
        return destination;
    }

    public String getStatus() {
        return status;
    }
}
