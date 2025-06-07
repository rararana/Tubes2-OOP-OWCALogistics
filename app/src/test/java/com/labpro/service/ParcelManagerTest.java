package com.labpro.service;

import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.model.DomesticShipment;
import com.labpro.enums.ParcelStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ParcelManagerTest {

    @TempDir
    Path tempDir;

    private ParcelManager parcelManager;
    private ShipmentManager shipmentManager;

    @BeforeEach
    void setUp() throws IOException {
        String testDataPath = tempDir.toString();
        RepositoryManager.getInstance().setBaseFilePath(testDataPath);

        // Create JSON files
        Path dataDir = tempDir.resolve("data");
        Files.createDirectories(dataDir);
        Files.write(dataDir.resolve("parcel.json"), "[]".getBytes());
        Files.write(dataDir.resolve("shipment.json"), "[]".getBytes());

        parcelManager = new ParcelManager();
        shipmentManager = new ShipmentManager();
    }

    @Test
    void testAddParcel() {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");

        boolean result = parcelManager.addParcel(parcel);

        assertTrue(result);
        assertNotNull(parcel.getID());
        assertEquals(ParcelStatus.Unregistered, parcel.getStatus());
        assertEquals(10.0, parcel.getLength());
        assertEquals(5.0, parcel.getWidth());
        assertEquals(3.0, parcel.getHeight());
        assertEquals(500.0, parcel.getWeight());
        assertEquals("Document", parcel.getType());
    }

    @Test
    void testGetParcelById() {
        Parcel parcel = new Parcel(15.0, 10.0, 5.0, 1000.0, "Package");
        parcelManager.addParcel(parcel);

        Parcel retrieved = parcelManager.getParcelById(parcel.getID());

        assertNotNull(retrieved);
        assertEquals(parcel.getID(), retrieved.getID());
        assertEquals(15.0, retrieved.getLength());
        assertEquals(10.0, retrieved.getWidth());
        assertEquals(5.0, retrieved.getHeight());
        assertEquals(1000.0, retrieved.getWeight());
        assertEquals("Package", retrieved.getType());
    }

    @Test
    void testGetParcelByIdNotFound() {
        Parcel result = parcelManager.getParcelById(999);
        assertNull(result);
    }

    @Test
    void testGetAllParcels() {
        Parcel parcel1 = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        Parcel parcel2 = new Parcel(20.0, 15.0, 10.0, 1500.0, "Package");
        Parcel parcel3 = new Parcel(5.0, 5.0, 5.0, 200.0, "Small Box");

        parcelManager.addParcel(parcel1);
        parcelManager.addParcel(parcel2);
        parcelManager.addParcel(parcel3);

        List<Parcel> allParcels = parcelManager.getAllParcels();

        assertEquals(3, allParcels.size());
        assertTrue(allParcels.stream().anyMatch(p -> p.getType().equals("Document")));
        assertTrue(allParcels.stream().anyMatch(p -> p.getType().equals("Package")));
        assertTrue(allParcels.stream().anyMatch(p -> p.getType().equals("Small Box")));
    }

    @Test
    void testUpdateParcelUnregistered() {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        parcel.setWeight(750.0);
        parcel.setType("Updated Document");
        parcel.setLength(12.0);
        boolean result = parcelManager.updateParcel(parcel);

        assertTrue(result);

        Parcel updated = parcelManager.getParcelById(parcel.getID());
        assertEquals(750.0, updated.getWeight());
        assertEquals("Updated Document", updated.getType());
        assertEquals(12.0, updated.getLength());
        assertEquals(ParcelStatus.Unregistered, updated.getStatus());
    }

    @Test
    void testUpdateParcelRegistered() {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        // Change status to Registered (should prevent updates)
        parcel.setStatus(ParcelStatus.Registered);
        parcel.setWeight(750.0);
        boolean result = parcelManager.updateParcel(parcel);

        assertFalse(result);
    }

    @Test
    void testDeleteParcel() {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        boolean result = parcelManager.deleteParcel(parcel.getID());

        assertTrue(result);
        assertNull(parcelManager.getParcelById(parcel.getID()));
    }

    @Test
    void testDeleteNonExistentParcel() {
        boolean result = parcelManager.deleteParcel(999);
        assertFalse(result);
    }

    @Test
    void testGetParcelStatusNotInShipment() {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        String status = parcelManager.getParcelStatus(parcel);

        assertEquals("Registered", status);
    }

    @Test
    void testGetParcelStatusInShipment() throws IOException {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        DomesticShipment shipment = new DomesticShipment("Jakarta", "Sender", "081111111111", "Receiver", "082222222222");
        shipmentManager.addShipment(shipment);
        shipmentManager.addParcelToShipment(shipment.getID(), parcel.getID());

        String status = parcelManager.getParcelStatus(parcel);

        assertEquals("WaitingConfirm", status);
    }

    @Test
    void testGetParcelStatusMultipleParcelsInShipment() throws IOException {
        Parcel parcel1 = new Parcel(10.0, 5.0, 3.0, 500.0, "Document1");
        Parcel parcel2 = new Parcel(15.0, 8.0, 5.0, 800.0, "Document2");
        parcelManager.addParcel(parcel1);
        parcelManager.addParcel(parcel2);

        DomesticShipment shipment = new DomesticShipment("Bandung", "Sender", "081111111111", "Receiver", "082222222222");
        shipmentManager.addShipment(shipment);
        shipmentManager.addParcelToShipment(shipment.getID(), parcel1.getID());
        shipmentManager.addParcelToShipment(shipment.getID(), parcel2.getID());

        String status1 = parcelManager.getParcelStatus(parcel1);
        String status2 = parcelManager.getParcelStatus(parcel2);

        assertEquals("WaitingConfirm", status1);
        assertEquals("WaitingConfirm", status2);
    }

    @Test
    void testGetParcelStatusAfterShipmentStatusUpdate() throws IOException {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        DomesticShipment shipment = new DomesticShipment("Surabaya", "Sender", "081111111111", "Receiver", "082222222222");
        shipmentManager.addShipment(shipment);
        shipmentManager.addParcelToShipment(shipment.getID(), parcel.getID());

        // Update shipment status
        shipment.updateCurrStatus(); // Should move to Proceed
        shipmentManager.updateShipment(shipment);

        String status = parcelManager.getParcelStatus(parcel);

        assertEquals("Proceed", status);
    }

    @Test
    void testMultipleParcelOperations() {
        // Add multiple parcels
        Parcel parcel1 = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        Parcel parcel2 = new Parcel(20.0, 15.0, 10.0, 1500.0, "Package");
        Parcel parcel3 = new Parcel(30.0, 25.0, 20.0, 3000.0, "Large Package");

        parcelManager.addParcel(parcel1);
        parcelManager.addParcel(parcel2);
        parcelManager.addParcel(parcel3);

        // Verify all added
        assertEquals(3, parcelManager.getAllParcels().size());

        // Update one
        parcel2.setWeight(1800.0);
        parcel2.setType("Updated Package");
        assertTrue(parcelManager.updateParcel(parcel2));

        // Delete one
        assertTrue(parcelManager.deleteParcel(parcel3.getID()));

        // Verify final state
        assertEquals(2, parcelManager.getAllParcels().size());

        Parcel updated = parcelManager.getParcelById(parcel2.getID());
        assertEquals(1800.0, updated.getWeight());
        assertEquals("Updated Package", updated.getType());

        assertNull(parcelManager.getParcelById(parcel3.getID()));
    }

    @Test
    void testParcelDimensionOperations() {
        Parcel parcel = new Parcel(25.5, 18.3, 12.7, 2500.0, "Custom Package");
        parcelManager.addParcel(parcel);

        Parcel retrieved = parcelManager.getParcelById(parcel.getID());

        // Test individual dimension getters
        assertEquals(25.5, retrieved.getLength());
        assertEquals(18.3, retrieved.getWidth());
        assertEquals(12.7, retrieved.getHeight());

        // Test dimension map
        assertEquals(3, retrieved.getDimension().size());
        assertEquals(25.5, retrieved.getDimension().get("length"));
        assertEquals(18.3, retrieved.getDimension().get("width"));
        assertEquals(12.7, retrieved.getDimension().get("height"));

        // Update dimensions
        retrieved.setLength(30.0);
        retrieved.setWidth(20.0);
        retrieved.setHeight(15.0);
        parcelManager.updateParcel(retrieved);

        Parcel updated = parcelManager.getParcelById(parcel.getID());
        assertEquals(30.0, updated.getLength());
        assertEquals(20.0, updated.getWidth());
        assertEquals(15.0, updated.getHeight());
    }
}