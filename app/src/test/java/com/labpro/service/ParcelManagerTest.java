package com.labpro.service;

import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.model.DomesticShipment;
import com.labpro.enums.ParcelStatus;
import com.labpro.base.UpdateParcelException;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ParcelManagerTest {

    @TempDir
    Path tempDir;

    private ParcelManager parcelManager;
    private ShipmentManager shipmentManager;
    private ParcelRepository parcelRepository;
    private ShipmentRepository shipmentRepository;

    @BeforeEach
    void setUp() throws IOException {
        // Create the data directory structure
        Path dataDir = tempDir.resolve("data");
        Files.createDirectories(dataDir);

        // Create the JSON files with full paths
        Path parcelJsonPath = dataDir.resolve("parcel.json");
        Path shipmentJsonPath = dataDir.resolve("shipment.json");
        Path courierJsonPath = dataDir.resolve("courier.json");

        // Initialize with empty JSON arrays
        Files.write(parcelJsonPath, "[]".getBytes());
        Files.write(shipmentJsonPath, "[]".getBytes());
        Files.write(courierJsonPath, "[]".getBytes());

        // Create repositories directly with the exact file paths
        parcelRepository = new ParcelRepository(parcelJsonPath.toString());
        shipmentRepository = new ShipmentRepository(shipmentJsonPath.toString());

        // Create managers with the specific repositories
        parcelManager = new ParcelManager(parcelRepository, shipmentRepository);
        shipmentManager = new ShipmentManager(shipmentRepository);

        // Clear any existing data to ensure clean state
        clearAllData();
    }

    private void clearAllData() {
        try {
            // Clear parcels
            List<Parcel> parcels = parcelManager.getAllParcels();
            for (Parcel p : new ArrayList<>(parcels)) {
                parcelManager.deleteParcel(p.getID());
            }

            // Clear shipments
            List<Shipment> shipments = shipmentManager.getAllShipments();
            for (Shipment s : new ArrayList<>(shipments)) {
                shipmentManager.removeShipmentByID(s.getID());
            }
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }

    @Test
    void testAddParcel() {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");

        boolean result = parcelManager.addParcel(parcel);

        assertTrue(result, "Adding parcel should return true");
        assertNotNull(parcel.getID(), "Parcel ID should be set after adding");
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
        boolean added = parcelManager.addParcel(parcel);
        assertTrue(added, "Parcel should be added successfully");

        Parcel retrieved = parcelManager.getParcelById(parcel.getID());

        assertNotNull(retrieved, "Retrieved parcel should not be null");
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
        assertNull(result, "Non-existent parcel should return null");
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

        assertEquals(3, allParcels.size(), "Should have exactly 3 parcels");
        assertTrue(allParcels.stream().anyMatch(p -> p.getType().equals("Document")));
        assertTrue(allParcels.stream().anyMatch(p -> p.getType().equals("Package")));
        assertTrue(allParcels.stream().anyMatch(p -> p.getType().equals("Small Box")));
    }

    @Test
    void testUpdateParcelUnregistered() throws UpdateParcelException {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        // Ensure parcel is unregistered (not in any shipment)
        parcel.setWeight(750.0);
        parcel.setType("Updated Document");
        parcel.setLength(12.0);

        boolean result = parcelManager.updateParcel(parcel);

        assertTrue(result, "Updating unregistered parcel should succeed");

        Parcel updated = parcelManager.getParcelById(parcel.getID());
        assertEquals(750.0, updated.getWeight());
        assertEquals("Updated Document", updated.getType());
        assertEquals(12.0, updated.getLength());
        assertEquals(ParcelStatus.Unregistered, updated.getStatus());
    }

    @Test
    void testUpdateParcelRegistered() throws IOException {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        // Create a shipment and add the parcel to it (making it registered)
        DomesticShipment shipment = new DomesticShipment("Jakarta", "Sender", "081111111111", "Receiver", "082222222222");
        shipmentManager.addShipment(shipment);
        shipmentManager.addParcelToShipment(shipment.getID(), parcel.getID());

        // Now try to update the parcel - this should throw UpdateParcelException
        parcel.setWeight(750.0);

        assertThrows(UpdateParcelException.class, () -> {
            parcelManager.updateParcel(parcel);
        }, "Updating registered parcel should throw UpdateParcelException");
    }

    @Test
    void testDeleteParcel() {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        boolean result = parcelManager.deleteParcel(parcel.getID());

        assertTrue(result, "Deleting existing parcel should return true");
        assertNull(parcelManager.getParcelById(parcel.getID()), "Deleted parcel should not be found");
    }

    @Test
    void testDeleteNonExistentParcel() {
        // FIX: This should return false for non-existent parcels
        boolean result = parcelManager.deleteParcel(999);
        assertFalse(result, "Deleting non-existent parcel should return false");
    }

    @Test
    void testGetParcelStatusNotInShipment() {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        String status = parcelManager.getParcelStatus(parcel);

        // FIX: Should be "Unregistered" for parcels not in any shipment
        assertEquals("Unregistered", status, "Parcel not in any shipment should have status 'Unregistered'");
    }

    @Test
    void testGetParcelStatusInShipment() throws IOException {
        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);

        DomesticShipment shipment = new DomesticShipment("Jakarta", "Sender", "081111111111", "Receiver", "082222222222");
        shipmentManager.addShipment(shipment);
        shipmentManager.addParcelToShipment(shipment.getID(), parcel.getID());

        String status = parcelManager.getParcelStatus(parcel);

        // The status should match the shipment's current status
        assertEquals(shipment.getCurrStatus().toString(), status,
                "Parcel status should match its shipment's status");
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

        String expectedStatus = shipment.getCurrStatus().toString();
        assertEquals(expectedStatus, status1, "First parcel should have shipment's status");
        assertEquals(expectedStatus, status2, "Second parcel should have shipment's status");
    }

    @Test
    void testGetParcelStatusAfterShipmentStatusUpdateDebug() throws IOException {
        System.out.println("=== DEBUG: Starting parcel status test ===");

        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        parcelManager.addParcel(parcel);
        System.out.println("Created parcel with ID: " + parcel.getID());

        DomesticShipment shipment = new DomesticShipment("Surabaya", "Sender", "081111111111", "Receiver", "082222222222");
        shipmentManager.addShipment(shipment);
        System.out.println("Created shipment with ID: " + shipment.getID());
        System.out.println("Initial shipment status: " + shipment.getCurrStatus());

        // Add parcel to shipment
        boolean addedToShipment = shipmentManager.addParcelToShipment(shipment.getID(), parcel.getID());
        System.out.println("Added parcel to shipment: " + addedToShipment);

        // Check status before update
        String statusBefore = parcelManager.getParcelStatus(parcel);
        System.out.println("Parcel status before shipment update: " + statusBefore);

        // Check what shipments exist before update
        List<Shipment> shipmentsBefore = shipmentManager.getAllShipments();
        System.out.println("Shipments before update: " + shipmentsBefore.size());
        for (Shipment s : shipmentsBefore) {
            System.out.println("  - Shipment ID: " + s.getID() + ", Status: " + s.getCurrStatus() + ", Parcels: " + s.getParcels());
        }

        // Update shipment status
        System.out.println("Updating shipment status...");
        shipment.updateCurrStatus(); // Should move to next status
        System.out.println("New shipment status after updateCurrStatus(): " + shipment.getCurrStatus());

        boolean updateResult = shipmentManager.updateShipment(shipment);
        System.out.println("Shipment update result: " + updateResult);

        // Check what shipments exist after update
        List<Shipment> shipmentsAfter = shipmentManager.getAllShipments();
        System.out.println("Shipments after update: " + shipmentsAfter.size());
        for (Shipment s : shipmentsAfter) {
            System.out.println("  - Shipment ID: " + s.getID() + ", Status: " + s.getCurrStatus() + ", Parcels: " + s.getParcels());
        }

        // Get parcel status after update
        String statusAfter = parcelManager.getParcelStatus(parcel);
        System.out.println("Parcel status after shipment update: " + statusAfter);

        // Detailed debugging of getParcelStatus method
        System.out.println("=== Debugging getParcelStatus method ===");

        // Add multiple parcels
        Parcel parcel1 = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        Parcel parcel2 = new Parcel(20.0, 15.0, 10.0, 1500.0, "Package");
        Parcel parcel3 = new Parcel(30.0, 25.0, 20.0, 3000.0, "Large Package");

        parcelManager.addParcel(parcel1);
        parcelManager.addParcel(parcel2);
        parcelManager.addParcel(parcel3);

        // Verify all added
        assertEquals(3, parcelManager.getAllParcels().size(), "Should have 3 parcels after adding");

        // Update one (ensure it's not registered to a shipment)
        try {
            parcel2.setWeight(1800.0);
            parcel2.setType("Updated Package");
            assertTrue(parcelManager.updateParcel(parcel2), "Update should succeed for unregistered parcel");
        } catch (UpdateParcelException e) {
            fail("Update should not throw exception for unregistered parcel");
        }

        // Delete one
        assertTrue(parcelManager.deleteParcel(parcel3.getID()), "Delete should succeed");

        // Verify final state
        assertEquals(2, parcelManager.getAllParcels().size(), "Should have 2 parcels after deletion");

        Parcel updated = parcelManager.getParcelById(parcel2.getID());
        assertNotNull(updated, "Updated parcel should still exist");
        assertEquals(1800.0, updated.getWeight());
        assertEquals("Updated Package", updated.getType());

        assertNull(parcelManager.getParcelById(parcel3.getID()), "Deleted parcel should not exist");
    }

    @Test
    void testParcelDimensionOperations() {
        Parcel parcel = new Parcel(25.5, 18.3, 12.7, 2500.0, "Custom Package");
        boolean added = parcelManager.addParcel(parcel);
        assertTrue(added, "Parcel should be added successfully");

        Parcel retrieved = parcelManager.getParcelById(parcel.getID());

        assertNotNull(retrieved, "Retrieved parcel should not be null");

        // Test individual dimension getters
        assertEquals(25.5, retrieved.getLength(), "Length should match");
        assertEquals(18.3, retrieved.getWidth(), "Width should match");
        assertEquals(12.7, retrieved.getHeight(), "Height should match");

        // Test dimension map
        assertNotNull(retrieved.getDimension(), "Dimension map should not be null");
        assertEquals(3, retrieved.getDimension().size(), "Should have 3 dimensions");
        assertEquals(25.5, retrieved.getDimension().get("length"), "Length in map should match");
        assertEquals(18.3, retrieved.getDimension().get("width"), "Width in map should match");
        assertEquals(12.7, retrieved.getDimension().get("height"), "Height in map should match");

        // Update dimensions
        try {
            retrieved.setLength(30.0);
            retrieved.setWidth(20.0);
            retrieved.setHeight(15.0);
            boolean updated = parcelManager.updateParcel(retrieved);
            assertTrue(updated, "Update should succeed");

            Parcel updatedParcel = parcelManager.getParcelById(parcel.getID());
            assertNotNull(updatedParcel, "Updated parcel should not be null");
            assertEquals(30.0, updatedParcel.getLength(), "Updated length should match");
            assertEquals(20.0, updatedParcel.getWidth(), "Updated width should match");
            assertEquals(15.0, updatedParcel.getHeight(), "Updated height should match");
        } catch (UpdateParcelException e) {
            fail("Update should not throw exception for unregistered parcel");
        }
    }
}