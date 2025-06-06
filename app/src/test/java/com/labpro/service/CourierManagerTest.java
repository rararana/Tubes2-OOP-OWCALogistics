package com.labpro.service;

import com.labpro.model.Courier;
import com.labpro.enums.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class CourierManagerTest {

    @TempDir
    Path tempDir;

    private CourierManager courierManager;

    @BeforeEach
    void setUp() throws IOException {
        // Set up test data directory
        String testDataPath = tempDir.toString();
        RepositoryManager.getInstance().setBaseFilePath(testDataPath);

        // Create courier.json file
        Path dataDir = tempDir.resolve("data");
        Files.createDirectories(dataDir);
        Path jsonFile = dataDir.resolve("courier.json");
        Files.write(jsonFile, "[]".getBytes());

        courierManager = new CourierManager();
    }

    @Test
    void testCreateValidCourier() throws IOException {
        Courier validCourier = new Courier("John Doe", Gender.Man, "photo.jpg", LocalDate.of(1990, 1, 1));

        boolean result = courierManager.createCourier(validCourier);

        assertTrue(result);
        assertNotNull(validCourier.getID());
        assertFalse(validCourier.getDeleted());
        assertEquals("John Doe", validCourier.getCourierName());
        assertEquals(Gender.Man, validCourier.getGender());
    }

    @Test
    void testCreateInvalidCourierShortName() throws IOException {
        Courier invalidCourier = new Courier("Jo", Gender.Man, "photo.jpg", LocalDate.of(1990, 1, 1));

        boolean result = courierManager.createCourier(invalidCourier);

        assertFalse(result);
    }

    @Test
    void testCreateInvalidCourierNullName() throws IOException {
        Courier invalidCourier = new Courier(null, Gender.Man, "photo.jpg", LocalDate.of(1990, 1, 1));

        boolean result = courierManager.createCourier(invalidCourier);

        assertFalse(result);
    }

    @Test
    void testCreateInvalidCourierNullGender() throws IOException {
        Courier invalidCourier = new Courier("John Doe", null, "photo.jpg", LocalDate.of(1990, 1, 1));

        boolean result = courierManager.createCourier(invalidCourier);

        assertFalse(result);
    }

    @Test
    void testCreateInvalidCourierEmptyName() throws IOException {
        Courier invalidCourier = new Courier("", Gender.Man, "photo.jpg", LocalDate.of(1990, 1, 1));

        boolean result = courierManager.createCourier(invalidCourier);

        assertFalse(result);
    }

    @Test
    void testGetAllCouriersExcludeDeleted() throws IOException {
        Courier courier1 = new Courier("Alice Smith", Gender.Woman, "alice.jpg", LocalDate.of(1985, 5, 15));
        Courier courier2 = new Courier("Bob Johnson", Gender.Man, "bob.jpg", LocalDate.of(1988, 10, 20));
        Courier courier3 = new Courier("Charlie Brown", Gender.Man, "charlie.jpg", LocalDate.of(1992, 3, 8));

        courierManager.createCourier(courier1);
        courierManager.createCourier(courier2);
        courierManager.createCourier(courier3);

        // Soft delete one courier
        courierManager.softDeleteCourier(courier2.getID());

        List<Courier> activeCouriers = courierManager.getAllCouriers(false);

        assertEquals(2, activeCouriers.size());
        assertTrue(activeCouriers.stream().noneMatch(Courier::getDeleted));
        assertTrue(activeCouriers.stream().anyMatch(c -> c.getCourierName().equals("Alice Smith")));
        assertTrue(activeCouriers.stream().anyMatch(c -> c.getCourierName().equals("Charlie Brown")));
        assertFalse(activeCouriers.stream().anyMatch(c -> c.getCourierName().equals("Bob Johnson")));
    }

    @Test
    void testGetAllCouriersIncludeDeleted() throws IOException {
        Courier courier1 = new Courier("Active Courier", Gender.Woman, "active.jpg", LocalDate.of(1985, 5, 15));
        Courier courier2 = new Courier("Deleted Courier", Gender.Man, "deleted.jpg", LocalDate.of(1988, 10, 20));

        courierManager.createCourier(courier1);
        courierManager.createCourier(courier2);

        courierManager.softDeleteCourier(courier2.getID());

        List<Courier> allCouriers = courierManager.getAllCouriers(true);

        assertEquals(2, allCouriers.size());
        assertTrue(allCouriers.stream().anyMatch(c -> c.getCourierName().equals("Active Courier") && !c.getDeleted()));
        assertTrue(allCouriers.stream().anyMatch(c -> c.getCourierName().equals("Deleted Courier") && c.getDeleted()));
    }

    @Test
    void testGetCourierByID() throws IOException {
        Courier courier = new Courier("Test Courier", Gender.Woman, "test.jpg", LocalDate.of(1992, 3, 10));
        courierManager.createCourier(courier);

        Courier retrieved = courierManager.getCourierByID(courier.getID());

        assertNotNull(retrieved);
        assertEquals(courier.getID(), retrieved.getID());
        assertEquals("Test Courier", retrieved.getCourierName());
        assertEquals(Gender.Woman, retrieved.getGender());
        assertEquals(LocalDate.of(1992, 3, 10), retrieved.getBirthDate());
    }

    @Test
    void testGetCourierByIDNotFound() throws IOException {
        Courier retrieved = courierManager.getCourierByID(999);

        assertNull(retrieved);
    }

    @Test
    void testUpdateCourier() throws IOException {
        Courier courier = new Courier("Original Name", Gender.Man, "original.jpg", LocalDate.of(1990, 1, 1));
        courierManager.createCourier(courier);

        courier.setCourierName("Updated Name");
        courier.setPhoto("updated.jpg");
        courier.setGender(Gender.Woman);
        boolean result = courierManager.updateCourier(courier);

        assertTrue(result);

        Courier updated = courierManager.getCourierByID(courier.getID());
        assertEquals("Updated Name", updated.getCourierName());
        assertEquals("updated.jpg", updated.getPhoto());
        assertEquals(Gender.Woman, updated.getGender());
    }

    @Test
    void testUpdateInvalidCourier() throws IOException {
        Courier courier = new Courier("Valid Name", Gender.Man, "photo.jpg", LocalDate.of(1990, 1, 1));
        courierManager.createCourier(courier);

        // Make it invalid
        courier.setCourierName("Ab"); // Too short
        boolean result = courierManager.updateCourier(courier);

        assertFalse(result);
    }

    @Test
    void testUpdateNonExistentCourier() throws IOException {
        Courier courier = new Courier("Valid Name", Gender.Man, "photo.jpg", LocalDate.of(1990, 1, 1));
        courier.setID(999); // Non-existent ID

        boolean result = courierManager.updateCourier(courier);

        assertFalse(result);
    }

    @Test
    void testSoftDeleteCourier() throws IOException {
        Courier courier = new Courier("To Delete", Gender.Woman, "delete.jpg", LocalDate.of(1991, 12, 25));
        courierManager.createCourier(courier);

        boolean result = courierManager.softDeleteCourier(courier.getID());

        assertTrue(result);

        // Should not appear in non-deleted list
        List<Courier> activeCouriers = courierManager.getAllCouriers(false);
        assertTrue(activeCouriers.stream().noneMatch(c -> c.getID().equals(courier.getID())));

        // Should appear in all list (including deleted)
        List<Courier> allCouriers = courierManager.getAllCouriers(true);
        assertTrue(allCouriers.stream().anyMatch(c -> c.getID().equals(courier.getID()) && c.getDeleted()));

        // Should still be retrievable by ID but marked as deleted
        Courier retrieved = courierManager.getCourierByID(courier.getID());
        assertNotNull(retrieved);
        assertTrue(retrieved.getDeleted());
    }

    @Test
    void testSoftDeleteNonExistentCourier() throws IOException {
        boolean result = courierManager.softDeleteCourier(999);
        assertFalse(result);
    }

    @Test
    void testMultipleCourierOperations() throws IOException {
        // Create multiple couriers
        Courier courier1 = new Courier("First Courier", Gender.Man, "first.jpg", LocalDate.of(1985, 1, 1));
        Courier courier2 = new Courier("Second Courier", Gender.Woman, "second.jpg", LocalDate.of(1990, 6, 15));
        Courier courier3 = new Courier("Third Courier", Gender.Man, "third.jpg", LocalDate.of(1995, 12, 31));

        courierManager.createCourier(courier1);
        courierManager.createCourier(courier2);
        courierManager.createCourier(courier3);

        // Verify all created
        List<Courier> all = courierManager.getAllCouriers(false);
        assertEquals(3, all.size());

        // Update one
        courier2.setCourierName("Updated Second Courier");
        courierManager.updateCourier(courier2);

        // Delete one
        courierManager.softDeleteCourier(courier3.getID());

        // Verify final state
        List<Courier> active = courierManager.getAllCouriers(false);
        assertEquals(2, active.size());

        Courier updated = courierManager.getCourierByID(courier2.getID());
        assertEquals("Updated Second Courier", updated.getCourierName());

        Courier deleted = courierManager.getCourierByID(courier3.getID());
        assertTrue(deleted.getDeleted());
    }
}