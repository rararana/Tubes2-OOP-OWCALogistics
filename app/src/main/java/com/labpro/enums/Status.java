package com.labpro.enums;

public enum Status {
    WaitingConfirm("Waiting for Confirmation", "The package is waiting for courier confirmation"),
    Proceed("Processed", "The package is being processed by the courier"),
    WaitingCourier("Waiting for Courier", "The package is waiting for the courier"),
    Sent("Sent", "The package is being delivered by the courier"),
    Arrived("Arrived at Destination", "The package has arrived at its destination"),
    Failed("Failed", "The package failed to be delivered");

    private final String status;
    private final String message;
    Status(String status, String message) {
        this.status = status;
        this.message = message;
    }
    public String getString() {
        return status;
    }
    public String getMessage() {
        return message;
    }
}