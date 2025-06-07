// File: src/test/java/com/labpro/service/ShipmentManagerTest.java
package com.labpro.service;

import com.labpro.model.*;
import com.labpro.repository.ShipmentRepository;
import com.labpro.enums.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ShipmentManagerTest {

    @TempDir
    Path tempDir;

    private ShipmentManager shipmentManager;
    private ShipmentRepository repository;

    @BeforeEach
    void setUp() throws IOException {
        Path dataDir = tempDir.resolve("data");
        Files.createDirectories(dataDir);

        Path jsonFile = dataDir.resolve("shipment.json");
        Files.write(jsonFile, "[]".getBytes());

        repository = new ShipmentRepository(jsonFile.toString());
        shipmentManager = new ShipmentManager(repository);
    }

    @Test
    void testAddShipment() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Jakarta", "Sender", "081234567890", "Receiver", "089876543210");

        Shipment result = shipmentManager.addShipment(shipment);

        assertNotNull(result);
        assertNotNull(result.getID());
        assertNotNull(result.getReceiptNumber());
        assertEquals("Jakarta", result.getDestination());
        assertTrue(result.getReceiptNumber().startsWith("LM"));
        assertEquals(Status.WaitingConfirm, result.getCurrStatus());
    }

    @Test
    void testAddInternationalShipment() throws IOException {
        CustomsInfo customsInfo = new CustomsInfo("TAX001", "/docs/customs.pdf");
        InternationalShipment shipment = new InternationalShipment("Singapore", "Int Sender", "081111111111",
                "Int Receiver", "082222222222", customsInfo);

        Shipment result = shipmentManager.addShipment(shipment);

        assertNotNull(result);
        assertInstanceOf(InternationalShipment.class, result);

        InternationalShipment intlResult = (InternationalShipment) result;
        assertEquals("TAX001", intlResult.getCustomsInfo().getTaxCode());
    }

    @Test
    void testGetShipmentByID() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Bandung", "TestSender", "081111111111", "TestReceiver", "082222222222");
        shipmentManager.addShipment(shipment);

        Shipment result = shipmentManager.getShipmentByID(shipment.getID());

        assertNotNull(result);
        assertEquals(shipment.getID(), result.getID());
        assertEquals("Bandung", result.getDestination());
        assertEquals("TestSender", result.getSenderName());
        assertEquals("TestReceiver", result.getReceiverName());
    }

    @Test
    void testGetShipmentByIDNotFound() throws IOException {
        Shipment result = shipmentManager.getShipmentByID(999);
        assertNull(result);
    }

    @Test
    void testGetAllShipments() throws IOException {
        DomesticShipment shipment1 = new DomesticShipment("Jakarta", "S1", "081111111111", "R1", "082222222222");
        InternationalShipment shipment2 = new InternationalShipment("Singapore", "S2", "083333333333", "R2", "084444444444",
                new CustomsInfo("TAX001", "/path/doc"));

        shipmentManager.addShipment(shipment1);
        shipmentManager.addShipment(shipment2);

        List<Shipment> result = shipmentManager.getAllShipments();

        assertEquals(2, result.size());
        assertTrue(result.get(0) instanceof DomesticShipment);
        assertTrue(result.get(1) instanceof InternationalShipment);
    }

    @Test
    void testRemoveShipmentByID() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Test", "S", "081111111111", "R", "082222222222");
        shipmentManager.addShipment(shipment);

        boolean result = shipmentManager.removeShipmentByID(shipment.getID());

        assertTrue(result);
        assertNull(shipmentManager.getShipmentByID(shipment.getID()));
    }

    @Test
    void testRemoveShipmentByIDNotFound() throws IOException {
        boolean result = shipmentManager.removeShipmentByID(999);
        assertFalse(result);
    }

    @Test
    void testAddParcelToShipment() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Test", "S", "081111111111", "R", "082222222222");
        shipmentManager.addShipment(shipment);

        boolean result = shipmentManager.addParcelToShipment(shipment.getID(), 101);

        assertTrue(result);
        Shipment updated = shipmentManager.getShipmentByID(shipment.getID());
        assertTrue(updated.getParcels().contains(101));
        assertEquals(1, updated.getParcels().size());
    }

    @Test
    void testAddMultipleParcelsToShipment() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Test", "S", "081111111111", "R", "082222222222");
        shipmentManager.addShipment(shipment);

        shipmentManager.addParcelToShipment(shipment.getID(), 101);
        shipmentManager.addParcelToShipment(shipment.getID(), 102);
        shipmentManager.addParcelToShipment(shipment.getID(), 103);

        Shipment updated = shipmentManager.getShipmentByID(shipment.getID());
        assertEquals(3, updated.getParcels().size());
        assertTrue(updated.getParcels().contains(101));
        assertTrue(updated.getParcels().contains(102));
        assertTrue(updated.getParcels().contains(103));
    }

    @Test
    void testAddParcelToShipmentNotFound() throws IOException {
        boolean result = shipmentManager.addParcelToShipment(999, 101);
        assertFalse(result);
    }

    @Test
    void testRemoveParcelFromShipment() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Test", "S", "081111111111", "R", "082222222222");
        shipmentManager.addShipment(shipment);
        shipmentManager.addParcelToShipment(shipment.getID(), 101);
        shipmentManager.addParcelToShipment(shipment.getID(), 102);

        boolean result = shipmentManager.removeParcelFromShipment(shipment.getID(), 101);

        assertTrue(result);
        Shipment updated = shipmentManager.getShipmentByID(shipment.getID());
        assertFalse(updated.getParcels().contains(101));
        assertTrue(updated.getParcels().contains(102));
        assertEquals(1, updated.getParcels().size());
    }

    @Test
    void testRemoveParcelFromShipmentNotFound() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Test", "S", "081111111111", "R", "082222222222");
        shipmentManager.addShipment(shipment);

        boolean result = shipmentManager.removeParcelFromShipment(shipment.getID(), 999);

        assertFalse(result);
    }

    @Test
    void testRemoveParcelFromNonExistentShipment() throws IOException {
        boolean result = shipmentManager.removeParcelFromShipment(999, 101);
        assertFalse(result);
    }

    @Test
    void testSearchShipments() throws IOException {
        DomesticShipment shipment1 = new DomesticShipment("Jakarta", "John", "081111111111", "Jane", "082222222222");
        DomesticShipment shipment2 = new DomesticShipment("Bandung", "Bob", "083333333333", "Alice", "084444444444");
        DomesticShipment shipment3 = new DomesticShipment("Surabaya", "Charlie", "085555555555", "Diana", "086666666666");

        shipmentManager.addShipment(shipment1);
        shipmentManager.addShipment(shipment2);
        shipmentManager.addShipment(shipment3);

        SearchCriteria criteria = new SearchCriteria("John", "All", null, null);
        List<Shipment> results = shipmentManager.searchShipments(criteria);

        assertEquals(1, results.size());
        assertEquals("John", results.get(0).getSenderName());
    }

    void testSearchShipmentsByDestination() throws IOException {
        DomesticShipment shipment1 = new DomesticShipment("Jakarta", "Sender1", "081111111111", "Receiver1", "082222222222");
        DomesticShipment shipment2 = new DomesticShipment("Bandung", "Sender2", "083333333333", "Receiver2", "084444444444");

        shipmentManager.addShipment(shipment1);
        shipmentManager.addShipment(shipment2);

        SearchCriteria criteria = new SearchCriteria("Jakarta", "All", null, null);
        List<Shipment> results = shipmentManager.searchShipments(criteria);

        assertEquals(1, results.size());
        assertEquals("Jakarta", results.get(0).getDestination());
    }

    @Test
    void testUpdateShipment() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Original", "Sender", "081111111111", "Receiver", "082222222222");
        shipmentManager.addShipment(shipment);

        shipment.setDestination("Updated Destination");
        boolean result = shipmentManager.updateShipment(shipment);

        assertTrue(result);
        Shipment updated = shipmentManager.getShipmentByID(shipment.getID());
        assertEquals("Updated Destination", updated.getDestination());
    }

    @Test
    void testUpdateNonExistentShipment() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Test", "Sender", "081111111111", "Receiver", "082222222222");
        shipment.setID(999); // Non-existent ID

        boolean result = shipmentManager.updateShipment(shipment);

        assertFalse(result);
    }
}