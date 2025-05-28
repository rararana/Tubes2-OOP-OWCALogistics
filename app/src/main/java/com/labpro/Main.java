package com.labpro;

import com.labpro.enums.Gender;
import com.labpro.enums.Status;
import com.labpro.model.Courier;
import com.labpro.model.CustomsInfo;
import com.labpro.model.DomesticShipment;
import com.labpro.model.InternationalShipment;
import com.labpro.model.Parcel;
import com.labpro.model.SearchCriteria;
import com.labpro.model.Shipment;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.ShipmentManager;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        // try run datastore and repository
        try {
            ParcelRepository parcelRepo = new ParcelRepository();
            CourierRepository courierRepo = new CourierRepository();
            ShipmentRepository shipmentRepo = new ShipmentRepository();

            System.out.println(System.getProperty("user.dir"));

            List<Parcel> parcels = parcelRepo.findAll();
            parcels.forEach(System.out::println);

            System.out.println("===============================");

            List<Shipment> shipments = shipmentRepo.findAll();
            for (Shipment s : shipments) {
                System.out.println(s.getClass().toString());
                System.out.println(s);
                System.out.print("Log: ");
                s.getLogs().forEach((key,val) -> System.out.println(key.toString() +"-" + val.toString()));
                System.out.println();

            }

            System.out.println("===============================");

            List<Courier> couriers = courierRepo.findAll();
            couriers.forEach(System.out::println);

            // add
            courierRepo.addItem(new Courier("Kelompok OOPS", Gender.Woman, "images/couriers/courier11.jpg", LocalDate.of(2005, 6, 8)));

        } catch (IOException exception) {
            System.out.println(exception.getMessage());
        }
    }

    // testing shipment management
    // public static void main(String[] args) {

    //     ShipmentManager manager = new ShipmentManager();

    //     // sample data (SORRY GAK PAHAM AKSES DATANYA)
    //     DomesticShipment d1 = new DomesticShipment();
    //     d1.setSenderName("Alice");
    //     d1.setReceiverName("Bob");
    //     d1.setDestination("Jakarta");
    //     d1.setCurrStatus(Status.Sent);
    //     manager.addShipment(d1);

    //     InternationalShipment i1 = new InternationalShipment();
    //     i1.setSenderName("Charlie");
    //     i1.setReceiverName("Diana");
    //     i1.setDestination("New York");
    //     i1.setCurrStatus(Status.WaitingConfirm);
    //     i1.setShipmentDate(LocalDate.now());
    //     // assuming CustomsInfo with taxCode exists
    //     CustomsInfo customs = new CustomsInfo("TX123", "path/to/document");
    //     i1.setCustomsInfo(customs);
    //     manager.addShipment(i1);

    //     InternationalShipment i2 = new InternationalShipment();
    //     i2.setSenderName("Eve");
    //     i2.setReceiverName("Frank");
    //     i2.setDestination("London");
    //     i2.setCurrStatus(Status.Proceed);
    //     CustomsInfo customs2 = new CustomsInfo("TX999", "path/to/another/document");
    //     i2.setCustomsInfo(customs2);
    //     manager.addShipment(i2);

    //     // search criteria for InternationalShipment
    //     SearchCriteria criteria = new SearchCriteria(null, "International", null, "TX123");

    //     // search international shipments based on criteria
    //     List<InternationalShipment> found = manager.searchShipments(criteria, InternationalShipment.class);

    //     System.out.println("Search results:");
    //     for (InternationalShipment shipment : found) {
    //         System.out.println("ID: " + shipment.getId() + ", Destination: " + shipment.getDestination() +
    //                 ", TaxCode: " + shipment.getCustomsInfo().getTaxCode());
    //     }

    //     // search criteria for DomesticShipment 
    //     SearchCriteria criteriaDomestic = new SearchCriteria("jakarta", "Domestic", null, null);
        
    //     // search domestic shipments based on criteria
    //     List<DomesticShipment> domesticResults = manager.searchShipments(criteriaDomestic, DomesticShipment.class);

    //     System.out.println("\nDomestic shipment search results:");
    //     for (DomesticShipment shipment : domesticResults) {
    //         System.out.println("ID: " + shipment.getId() + ", Receiver: " + shipment.getReceiverName());
    //     }
    // }
}