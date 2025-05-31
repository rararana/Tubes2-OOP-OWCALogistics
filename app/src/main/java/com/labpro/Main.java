package com.labpro;

import com.labpro.enums.Gender;
import com.labpro.model.Courier;
import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import javafx.beans.Observable;
import javafx.collections.ObservableList;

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

            ObservableList<Shipment> shipments = shipmentRepo.findAll();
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
}