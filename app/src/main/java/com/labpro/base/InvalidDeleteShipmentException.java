package com.labpro.base;

public class InvalidDeleteShipmentException extends Exception {
    public InvalidDeleteShipmentException(){
        super("Shipment has already been sent and cannot be deleted.");
    }
}
