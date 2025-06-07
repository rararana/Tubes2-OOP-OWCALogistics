package com.labpro.service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import com.labpro.model.Courier;
import com.labpro.repository.CourierRepository;
import com.labpro.enums.Gender;
import java.time.LocalDate;

class CourierManagerTest {

    private CourierManager courierManager;
    private CourierRepository courierRepository;
    private Path tempFile;

    @BeforeEach
    void setUp() throws IOException {
        // Create temporary file for each test
        tempFile = Files.createTempFile("courier", ".json");
        Files.write(tempFile, "[]".getBytes());

        // Create repository with temp file
        courierRepository = new CourierRepository(tempFile.toString());
        courierManager = new CourierManager(courierRepository);

        // Ensure clean state
        List<Courier> all = courierRepository.findAll();
        for (Courier c : all) {
            courierRepository.delete(c.getID());
        }
    }

    @AfterEach
    void tearDown() throws IOException {
        if (tempFile != null && Files.exists(tempFile)) {
            Files.delete(tempFile);
        }
    }

    @Test
    void testCreateValidCourier() throws IOException {
        Courier courier = new Courier();
        courier.setID(1);
        courier.setCourierName("John Doe");
        courier.setGender(Gender.Man);

        boolean result = courierManager.createCourier(courier);

        assertTrue(result, "Creating valid courier should return true");

        // Verify it was actually saved
        Courier saved = courierManager.getCourierByID(1);
        assertNotNull(saved);
        assertEquals("John Doe", saved.getCourierName());
        assertFalse(saved.getDeleted());
    }

    @Test
    void testGetAllCouriersExcludeDeletedDebug() throws IOException {

        List<Courier> existing = courierManager.getAllCouriers(true);

        Courier courier1 = new Courier();
        courier1.setID(1);
        courier1.setCourierName("John Doe");
        courier1.setGender(Gender.Man);
        courierManager.createCourier(courier1);

        Courier courier2 = new Courier();
        courier2.setID(2);
        courier2.setCourierName("Jane Doe");
        courier2.setGender(Gender.Woman);
        courierManager.createCourier(courier2);

        List<Courier> allBefore = courierManager.getAllCouriers(true);

        boolean deleteResult = courierManager.softDeleteCourier(2);

        List<Courier> allAfter = courierManager.getAllCouriers(true);

        List<Courier> nonDeleted = courierManager.getAllCouriers(false);

        assertEquals(1, nonDeleted.size(), "Should have exactly 1 non-deleted courier");
    }

    @Test
    void testGetAllCouriersIncludeDeleted() throws IOException {
        Courier courier1 = createTestCourier(1, "John Doe");
        Courier courier2 = createTestCourier(2, "Jane Doe");
        courier2.setDeleted(true);

        courierManager.createCourier(courier1);
        courierManager.createCourier(courier2);

        List<Courier> result = courierManager.getAllCouriers(true);

        assertEquals(2, result.size(), "Should return all couriers including deleted");
    }

    private Courier createTestCourier(int id, String name) {
        Courier courier = new Courier();
        courier.setID(id);
        courier.setCourierName(name);
        courier.setGender(Gender.Man);
        return courier;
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

        courier.setCourierName("Ab");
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