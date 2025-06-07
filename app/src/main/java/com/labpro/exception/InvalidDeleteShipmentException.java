package com.labpro.exception;

public class InvalidDeleteShipmentException extends Exception {
    public InvalidDeleteShipmentException(){
        super("Shipment has already been sent and cannot be deleted.");
    }
}
