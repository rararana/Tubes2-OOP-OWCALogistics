package com.labpro.service;

import com.labpro.model.Courier;
import com.labpro.model.Shipment;
import com.labpro.enums.Status;

import java.time.format.DateTimeFormatter;
import java.util.Map;

public class ShipmentTracking {
    public static void printShipmentDetails(Shipment shipment, Courier courier) {
        System.out.println("=== Shipment Details (ID: " + shipment.getID() + ") ===");
        System.out.println("Current Status: " + shipment.getCurrStatus().getString());

        System.out.println("\n-- Parcels --");
        if (shipment.getIDParcels().isEmpty()) {
            System.out.println("No parcels have been added.");
        } else {
            shipment.getIDParcels().forEach(parcelID -> System.out.println("- Parcel ID: " + parcelID));
        }

        System.out.println("\n-- Courier Information --");
        if (courier != null) {
            System.out.println("Name: " + courier.getCourierName());
        } else {
            System.out.println("Courier not assigned yet.");
        }

        System.out.println("\n-- Sender Information --");
        System.out.println("Name   : " + shipment.getSenderName());
        System.out.println("Contact: " + shipment.getSenderTelp());

        System.out.println("\n-- Receiver Information --");
        System.out.println("Name   : " + shipment.getReceiverName());
        System.out.println("Contact: " + shipment.getReceiverTelp());

        System.out.println("\n-- Shipment Status Log --");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH.mm");
        if (shipment.getLogs().isEmpty()) {
            System.out.println("No status logs available.");
        } else {
            for (Map.Entry<Status, java.time.LocalDateTime> entry : shipment.getLogs().entrySet()) {
                Status status = entry.getKey();
                String formattedDate = entry.getValue().format(formatter);
                System.out.printf("%s - %s - %s%n", formattedDate, status.getString(), status.getMessage());
            }
        }

        System.out.println(); 
    }
}
