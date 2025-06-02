package com.labpro;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.labpro.model.InternationalShipment;
import com.labpro.model.SearchCriteria;
import com.labpro.model.Shipment;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.ParcelManager;
import com.labpro.service.ShipmentManager;
import com.labpro.service.ShipmentSearcherImpl;


public class Main {
    // public static void main(String[] args) throws IOException {
    //     // try run datastore and repository
    //     try {
    //         ParcelRepository parcelRepo = new ParcelRepository();
    //         CourierRepository courierRepo = new CourierRepository();
    //         ShipmentRepository shipmentRepo = new ShipmentRepository();

    //         System.out.println(System.getProperty("user.dir"));

    //         List<Parcel> parcels = parcelRepo.findAll();
    //         parcels.forEach(System.out::println);

    //         System.out.println("===============================");

    //         List<Shipment> shipments = shipmentRepo.findAll();
    //         for (Shipment s : shipments) {
    //             System.out.println(s.getClass().toString());
    //             System.out.println(s);
    //             System.out.print("Log: ");
    //             s.getLogs().forEach((key,val) -> System.out.println(key.toString() +"-" + val.toString()));
    //             System.out.println();

    //         }

    //         System.out.println("===============================");

    //         List<Courier> couriers = courierRepo.findAll();
    //         couriers.forEach(System.out::println);

    //         // add
    //         courierRepo.addItem(new Courier("Kelompok OOPS", Gender.Woman, "images/couriers/courier11.jpg", LocalDate.of(2005, 6, 8)));

    //     } catch (IOException exception) {
    //         System.out.println(exception.getMessage());
    //     }
    // }
 
    // how to run:
    // /usr/bin/env /usr/lib/jvm/java-17-openjdk-amd64/bin/java @/tmp/cp_1pdka5rvf68ptge25ahrbnpia.argfile com.labpro.Main 
    public static void main(String[] args) {
        try {
            // Repositories
            ParcelRepository parcelRepo = new ParcelRepository();
            CourierRepository courierRepo = new CourierRepository();
            ShipmentRepository shipmentRepo = new ShipmentRepository();

            // Managers
            ShipmentManager shipmentManager = new ShipmentManager();
            ParcelManager parcelManager = new ParcelManager();

            // ====================== Print Existing Data ======================
            System.out.println("== Current Parcels ==");
            parcelRepo.findAll().forEach(System.out::println);
            System.out.println("===============================");

            System.out.println("\n== Current Couriers ==");
            courierRepo.findAll().forEach(System.out::println);
            System.out.println("===============================");

            System.out.println("\n== Current Shipments ==");
            List<Shipment> shipments = shipmentRepo.findAll();
            for (Shipment s : shipments) {
                // System.out.println(s.getClass().toString());
                System.out.println(s);
                System.out.print("Log: ");
                s.getLogs().forEach((key,val) -> System.out.println(key.toString() +"-" + val.toString()));
                if (s instanceof InternationalShipment) {
                    System.out.println("Tax code: " + ((InternationalShipment) s).getCustomsInfo().getTaxCode());
                    System.out.print("Doc path: " + ((InternationalShipment) s).getCustomsInfo().getDocumentPath());
                    System.out.println();
                }
                System.out.println();

            }

            System.out.println("===============================");

           // ====================== Search Shipments Example ======================
            SearchCriteria criteria = new SearchCriteria("Jakarta", "Domestic", null, null);

            ShipmentSearcherImpl<Shipment> searcher = new ShipmentSearcherImpl<>(shipments);
            List<Shipment> results = new ArrayList<>(searcher.search(criteria));

            System.out.println("\n== Search Results ==");
            if (results.isEmpty()) {
                System.out.println("No shipments matched the criteria.");
            } else {
                for (Shipment s : results) {
                    System.out.println(s);
                    System.out.println("Status: " + s.getCurrStatus());
                    if (s instanceof InternationalShipment) {
                        System.out.println("Tax Code: " + ((InternationalShipment) s).getCustomsInfo().getTaxCode());
                    }
                    System.out.println("-------------------------");
                }
            }

        } catch (IOException e) {
            System.out.println("IO Error: " + e.getMessage());
        }
    }
}