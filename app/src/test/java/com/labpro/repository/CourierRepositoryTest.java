package com.labpro.repository;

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

public class CourierRepositoryTest {

    @TempDir
    Path tempDir;

    private CourierRepository repository;

    @BeforeEach
    void setUp() throws IOException {
        Path dataDir = tempDir.resolve("data");
        Files.createDirectories(dataDir);

        Path jsonFile = dataDir.resolve("courier.json");
        Files.write(jsonFile, "[]".getBytes());

        // Updated constructor - (filepath, isJson)
        repository = new CourierRepository(jsonFile.toString(), true);
    }

    @Test
    void testAddCourier() throws IOException {
        Courier courier = new Courier("John Doe", Gender.Man, "photo.jpg", LocalDate.of(1990, 1, 1));

        repository.addItem(courier);

        assertNotNull(courier.getID());
        assertEquals(1, courier.getID().intValue());
        assertFalse(courier.getDeleted());
    }

    @Test
    void testFindByID() throws IOException {
        Courier courier = new Courier("Jane Smith", Gender.Woman, "photo2.jpg", LocalDate.of(1985, 5, 15));
        repository.addItem(courier);

        Courier found = repository.findByID(courier.getID());

        assertNotNull(found);
        assertEquals("Jane Smith", found.getCourierName());
        assertEquals(Gender.Woman, found.getGender());
        assertEquals(LocalDate.of(1985, 5, 15), found.getBirthDate());
    }

    @Test
    void testFindByIDNotFound() throws IOException {
        Courier found = repository.findByID(999);
        assertNull(found);
    }

    @Test
    void testFindAll() throws IOException {
        Courier courier1 = new Courier("Alice", Gender.Woman, "alice.jpg", LocalDate.of(1992, 3, 10));
        Courier courier2 = new Courier("Bob", Gender.Man, "bob.jpg", LocalDate.of(1988, 7, 20));

        repository.addItem(courier1);
        repository.addItem(courier2);

        List<Courier> all = repository.findAll();

        assertEquals(2, all.size());
    }

    @Test
    void testUpdate() throws IOException {
        Courier courier = new Courier("Original Name", Gender.Man, "original.jpg", LocalDate.of(1990, 1, 1));
        repository.addItem(courier);

        courier.setCourierName("Updated Name");
        courier.setPhoto("updated.jpg");
        repository.update(courier);

        Courier updated = repository.findByID(courier.getID());
        assertEquals("Updated Name", updated.getCourierName());
        assertEquals("updated.jpg", updated.getPhoto());
    }

    @Test
    void testDelete() throws IOException {
        Courier courier = new Courier("To Delete", Gender.Woman, "delete.jpg", LocalDate.of(1991, 12, 25));
        repository.addItem(courier);

        boolean deleted = repository.delete(courier.getID());

        assertTrue(deleted);
        assertNull(repository.findByID(courier.getID()));
    }

    @Test
    void testDeleteNonExistent() throws IOException {
        boolean deleted = repository.delete(999);
        assertFalse(deleted);
    }

    @Test
    void testGetLastID() throws IOException {
        // Empty repository should return null
        assertNull(repository.getLastID());

        Courier courier1 = new Courier("First", Gender.Man, "1.jpg", LocalDate.of(1990, 1, 1));
        Courier courier2 = new Courier("Second", Gender.Woman, "2.jpg", LocalDate.of(1991, 2, 2));

        repository.addItem(courier1);
        repository.addItem(courier2);

        assertEquals(2, repository.getLastID().intValue());
    }

    @Test
    void testMultipleCouriers() throws IOException {
        // Test adding multiple couriers and verify IDs are sequential
        for (int i = 1; i <= 5; i++) {
            Courier courier = new Courier("Courier " + i, Gender.Man, "photo" + i + ".jpg",
                    LocalDate.of(1990 + i, 1, 1));
            repository.addItem(courier);
            assertEquals(i, courier.getID().intValue());
        }

        List<Courier> all = repository.findAll();
        assertEquals(5, all.size());
    }

    // Test XML format as well
    @Test
    void testXMLFormat() throws IOException {
        Path dataDir = tempDir.resolve("data_xml");
        Files.createDirectories(dataDir);

        Path xmlFile = dataDir.resolve("courier.xml");
        Files.write(xmlFile, "<?xml version=\"1.0\" encoding=\"UTF-8\"?><ArrayList/>".getBytes());

        CourierRepository xmlRepository = new CourierRepository(xmlFile.toString(), false);

        Courier courier = new Courier("XML Test", Gender.Man, "xml.jpg", LocalDate.of(1990, 1, 1));
        xmlRepository.addItem(courier);

        assertNotNull(courier.getID());
        
        Courier found = xmlRepository.findByID(courier.getID());
        assertNotNull(found);
        assertEquals("XML Test", found.getCourierName());
    }
}