package com.labpro.enums;

public enum Status {
    WaitingConfirm("Waiting for Confirmation", "Waiting for courier confirmation"),
    Proceed("Processed", "Being processed by the courier"),
    WaitingCourier("Waiting for Courier", "Waiting for the courier"),
    Sent("Sent", "Being delivered by the courier"),
    Arrived("Arrived at Destination", "Arrived at its destination"),
    Failed("Failed", "Failed to be delivered");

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

    public static Status fromString(String statusString) {
        for (Status s : Status.values()) {
            if (s.status.equals(statusString)) {
                return s;
            }
        }
        return null;
    }
}