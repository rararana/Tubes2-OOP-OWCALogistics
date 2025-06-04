package com.labpro.base;

public class UpdateParcelException extends RuntimeException {
    public UpdateParcelException() {
        super("Cannot edit parcel! Parcel is already registered to a shipment.");
    }
}
