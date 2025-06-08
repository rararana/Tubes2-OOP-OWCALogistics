package com.labpro.controller;

import com.labpro.enums.Status;

public class ShipmentSummary {
    private int id;
    private String receiverName;
    private String destination;
    private Status status;
    private String statusText; // <--- TAMBAHKAN FIELD INI
    private boolean editing = false;

    public ShipmentSummary(int id, String receiverName, String destination, Status status) {
        this.id = id;
        this.receiverName = receiverName;
        this.destination = destination;
        this.status = status;
        this.statusText = status.toString(); 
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

    public Status getStatus() {
        return status;
    }

    public String getStatusText(){
        return statusText;
    }

    public void setStatusText(String statusText){
        this.statusText = statusText;
    }

    public void setStatus(Status status){
        this.status = status;
        this.statusText = status.toString();
    }

    public Boolean isEditing(){
        return editing;
    }

    public void setEditing(Boolean b){
        this.editing = b;
    }

}