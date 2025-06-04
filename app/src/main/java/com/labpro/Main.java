package com.labpro;

import java.io.IOException;
import java.util.List;

import com.labpro.model.Courier;
import com.labpro.model.User;
import com.labpro.model.DomesticShipment;
import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.model.InternationalShipment;
import com.labpro.plugin.GenerateReport;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.Authentication;
import com.labpro.service.SessionManager;

public class Main {
     public static void main(String[] args) throws IOException {
         // try run datastore and repository
         try {
             ParcelRepository parcelRepo = new ParcelRepository();
             CourierRepository courierRepo = new CourierRepository();
             ShipmentRepository shipmentRepo = new ShipmentRepository();

//             System.out.println(System.getProperty("user.dir"));

             List<Shipment> shipments = shipmentRepo.findAll();
             GenerateReport<Shipment> pdfGenerator = new GenerateReport<>("report", shipments);
             pdfGenerator.execute();

//             System.out.println("===============================");
//
//             List<Shipment> shipments = shipmentRepo.findAll();
//             for (Shipment s : shipments) {
//                 System.out.println(s.getClass().toString());
//                 System.out.println(s);
//                 System.out.print("Log: ");
//                 s.getLogs().forEach((key,val) -> System.out.println(key.toString() +"-" + val.toString()));
//                 System.out.println();
//
//             }
//
//             System.out.println("===============================");
//
//             List<Courier> couriers = courierRepo.findAll();
//             couriers.forEach(System.out::println);

             // add
//             courierRepo.addItem(new Courier("Kelompok OOPS", Gender.Woman, "images/couriers/courier11.jpg", LocalDate.of(2005, 6, 8)));

         } catch (IOException exception) {
             System.out.println(exception.getMessage());
         }
     }
}

    // access to data is broken bcs ada yg diganti-ganti 
    // how to run:
    // /usr/bin/env /usr/lib/jvm/java-17-openjdk-amd64/bin/java @/tmp/cp_1pdka5rvf68ptge25ahrbnpia.argfile com.labpro.Main 
//    public static void main(String[] args) {
//        try {
//            Authentication auth = new Authentication();
//
//            // 1. Coba login sebagai admin
//            System.out.println("=== TEST: Login sebagai admin ===");
//            auth.login(Authentication.adminUsername);
//            System.out.println("Session logged in? " + SessionManager.getInstance().isLoggedIn());
//            User current = SessionManager.getInstance().getCurrentUser();
//            // System.out.println("User saat ini: " + (current != null ? current.getUsername() + " (" + current.getRole() + ")" : "null"));
//
//            // 2. Logout admin
//            System.out.println("\n=== TEST: Logout admin ===");
//            auth.logout();
//            System.out.println("Session logged in? " + SessionManager.getInstance().isLoggedIn());
//
//            // 3. Ambil salah satu courier dari repository untuk di-test login
//            CourierRepository courierRepo = new CourierRepository();
//            List<Courier> allCouriers = courierRepo.findAll();
//            if (!allCouriers.isEmpty()) {
//                String courierName = allCouriers.get(0).getCourierName();
//
//                // 4. Coba login sebagai courier
//                System.out.println("\n=== TEST: Login sebagai courier \"" + courierName + "\" ===");
//                auth.login(courierName);
//                System.out.println("Session logged in? " + SessionManager.getInstance().isLoggedIn());
//                current = SessionManager.getInstance().getCurrentUser();
//                // System.out.println("User saat ini: " + (current != null ? current.getUsername() + " (" + current.getRole() + ")" : "null"));
//
//                // 5. Logout courier
//                System.out.println("\n=== TEST: Logout courier ===");
//                auth.logout();
//                System.out.println("Session logged in? " + SessionManager.getInstance().isLoggedIn());
//            } else {
//                System.err.println("Repository courier kosong. Tambahkan data courier terlebih dahulu untuk menguji login courier.");
//            }
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
        // try {
        //     // Repositories
        //     ParcelRepository parcelRepo = new ParcelRepository();
        //     CourierRepository courierRepo = new CourierRepository();
        //     ShipmentRepository shipmentRepo = new ShipmentRepository();

        //     // Managers
        //     ShipmentManager shipmentManager = new ShipmentManager();
        //     ParcelManager parcelManager = new ParcelManager();

        //     // ====================== Print Existing Data ======================
        //     System.out.println("== Current Parcels ==");
        //     parcelRepo.findAll().forEach(System.out::println);
        //     System.out.println("===============================");

        //     System.out.println("\n== Current Couriers ==");
        //     courierRepo.findAll().forEach(System.out::println);
        //     System.out.println("===============================");

        //     System.out.println("\n== Current Shipments ==");
        //     List<Shipment> shipments = shipmentRepo.findAll();
        //     for (Shipment s : shipments) {
        //         System.out.println(s.getClass().toString());
        //         System.out.println(s);
        //         System.out.print("Log: ");
        //         s.getLogs().forEach((key,val) -> System.out.println(key.toString() +"-" + val.toString()));
        //         if (s instanceof InternationalShipment) {
        //             System.out.println("Tax code: " + ((InternationalShipment) s).getCustomsInfo().getTaxCode());
        //             System.out.print("Doc path: " + ((InternationalShipment) s).getCustomsInfo().getDocumentPath());
        //             System.out.println();
        //         }
        //         System.out.println();

        //     }

        //     System.out.println("===============================");

//    public static void main(String[] args) {
//        try {
//            // Repositories
//            ParcelRepository parcelRepo = new ParcelRepository();
//            CourierRepository courierRepo = new CourierRepository();
//            ShipmentRepository shipmentRepo = new ShipmentRepository();
//
//            // Managers
//            ShipmentManager shipmentManager = new ShipmentManager();
//            ParcelManager parcelManager = new ParcelManager();
//
//            // ====================== Print Existing Data ======================
//            System.out.println("== Current Parcels ==");
//            parcelRepo.findAll().forEach(System.out::println);
//            System.out.println("===============================");
//
//            System.out.println("\n== Current Couriers ==");
//            courierRepo.findAll().forEach(System.out::println);
//            System.out.println("===============================");
//
//            System.out.println("\n== Current Shipments ==");
//            List<Shipment> shipments = shipmentRepo.findAll();
//            for (Shipment s : shipments) {
//                System.out.println(s.getClass().toString());
//                System.out.println(s);
//                System.out.print("Log: ");
//                s.getLogs().forEach((key,val) -> System.out.println(key.toString() +"-" + val.toString()));
//                if (s instanceof InternationalShipment) {
//                    System.out.println("Tax code: " + ((InternationalShipment) s).getCustomsInfo().getTaxCode());
//                    System.out.print("Doc path: " + ((InternationalShipment) s).getCustomsInfo().getDocumentPath());
//                    System.out.println();
//                }
//                System.out.println();
//
//            }
//
//            System.out.println("===============================");

//            // ====================== Add Sample Parcel ======================
//            Parcel newParcel = new Parcel();
//            newParcel.setWeight(1500);
//            newParcel.setType("Documents");
//            Map<String, Double> dimensions = new HashMap<>();
//            dimensions.put("Length", 30d);
//            dimensions.put("Width", 20d);
//            dimensions.put("Height", 10d);
//            newParcel.setDimension(dimensions);
//
//            parcelRepo.addItem(newParcel);
//            System.out.println("\nAdded Parcel: " + newParcel);
//
//            // ====================== Add Sample Courier ======================
//            Courier newCourier = new Courier("John Doe", Gender.Man, "images/couriers/john.jpg", LocalDate.of(1990, 1, 1));
//            courierRepo.addItem(newCourier);
//            System.out.println("Added Courier: " + newCourier);
//
//            // ====================== Add Sample Shipment ======================
//            DomesticShipment shipment = new DomesticShipment("Jakarta", "Alice", "0811111111", "Bob", "0822222222");
//            shipment.addIDParcel(newParcel.getID());  // Link parcel to shipment
//            shipment.setIDCourier(newCourier.getID()); // Assign courier
//            shipmentRepo.addItem(shipment);
//            System.out.println("Added Shipment: " + shipment);
//
//            // ====================== Print Shipment Logs ======================
//            System.out.println("\n== Shipment Logs ==");
//            shipment.getLogs().forEach((status, timestamp) ->
//                System.out.println(status + " - " + timestamp));
//
//            // ====================== Print Parcels for This Shipment ======================
//            System.out.println("\n== Parcels in Shipment ID: " + shipment.getID() + " ==");
//            parcelManager.printParcelsForShipment(shipment.getIDParcels());

        // } catch (IOException e) {
        //     System.out.println("IO Error: " + e.getMessage());
        // }

        // try {
        //     ParcelRepository parcelRepo = new ParcelRepository();
        //     CourierRepository courierRepo = new CourierRepository();
        //     ShipmentRepository shipmentRepo = new ShipmentRepository();

        //     System.out.println(System.getProperty("user.dir"));

        //     List<Parcel> parcels = parcelRepo.findAll();
        //     parcels.forEach(System.out::println);

        //     System.out.println("===============================");

        //     List<Shipment> shipments = shipmentRepo.findAll();
        //     for (Shipment s : shipments) {
        //         System.out.println(s.getClass().toString());
        //         System.out.println(s);
        //         System.out.print("Log: ");
        //         s.getLogs().forEach((key,val) -> System.out.println(key.toString() +"-" + val.toString()));
        //         System.out.println();

        //     }

        //     System.out.println("===============================");

        //     List<Courier> couriers = courierRepo.findAll();
        //     couriers.forEach(System.out::println);

        //     // add
        //     // courierRepo.addItem(new Courier("Kelompok OOPS", Gender.Woman, "images/couriers/courier11.jpg", LocalDate.of(2005, 6, 8)));

        //     // Setup dummy courierId (ganti sesuai data real di repository-mu)
        //     int testCourierId = 1;

        //     // Buat instance dashboard
        //     CourierDashboard dashboard = new CourierDashboard(testCourierId);

        //     // Print shipment summaries
        //     System.out.println("== Summary of Shipments ==");
        //     for (ShipmentSummary summary : dashboard.getSummaryByCourierId(testCourierId)) {
        //         System.out.println(
        //             "ID: " + summary.getId() +
        //             ", Receiver: " + summary.getReceiverName() +
        //             ", Destination: " + summary.getDestination() +
        //             ", Status: " + summary.getStatus()
        //         );
        //     }

        //     // Print parcels
        //     System.out.println("\n== Parcels of Courier ==");
        //     for (Parcel p : dashboard.getParcelsByCourierId()) {
        //         System.out.println(p);
        //     }

        //     // Coba update status (misal shipmentId = 1 dan parcelId = 1)
        //     System.out.println("\n== Try Update Shipment Status ==");
        //     dashboard.handleSave(Status.WaitingCourier, 1, 1); // pastikan status ini benar urutannya

        // } catch (IOException e) {
        //     e.printStackTrace();
        // }
//    }
//}
//        } catch (IOException e) {
//            System.out.println("IO Error: " + e.getMessage());
//        }
//    }
//}
