package com.labpro.repository;

import com.labpro.model.Parcel;
import com.labpro.enums.ParcelStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ParcelRepositoryTest {

    @TempDir
    Path tempDir;

    private ParcelRepository repository;

    @BeforeEach
    void setUp() throws IOException {
        Path dataDir = tempDir.resolve("data");
        Files.createDirectories(dataDir);

        Path jsonFile = dataDir.resolve("parcel.json");
        Files.write(jsonFile, "[]".getBytes());

        // Updated constructor - (filepath, isJson)
        repository = new ParcelRepository(jsonFile.toString(), true);
    }

    @Test
    void testAddParcelWithIDGeneration() throws IOException {
        Parcel parcel1 = new Parcel(10.0, 5.0, 3.0, 500.0, "Document");
        Parcel parcel2 = new Parcel(20.0, 15.0, 10.0, 1500.0, "Package");

        repository.addItem(parcel1);
        repository.addItem(parcel2);

        assertEquals(1, parcel1.getID().intValue());
        assertEquals(2, parcel2.getID().intValue());
        assertEquals(ParcelStatus.Unregistered, parcel1.getStatus());
        assertEquals(ParcelStatus.Unregistered, parcel2.getStatus());
    }

    @Test
    void testParcelProperties() throws IOException {
        Parcel parcel = new Parcel(12.5, 8.5, 4.2, 750.5, "Fragile");
        repository.addItem(parcel);

        Parcel retrieved = repository.findByID(parcel.getID());

        assertNotNull(retrieved);
        assertEquals(12.5, retrieved.getLength());
        assertEquals(8.5, retrieved.getWidth());
        assertEquals(4.2, retrieved.getHeight());
        assertEquals(750.5, retrieved.getWeight());
        assertEquals("Fragile", retrieved.getType());
        assertEquals(ParcelStatus.Unregistered, retrieved.getStatus());
    }

    @Test
    void testParcelDimensions() throws IOException {
        Parcel parcel = new Parcel(25.0, 15.0, 10.0, 2000.0, "Large Package");
        repository.addItem(parcel);

        Parcel retrieved = repository.findByID(parcel.getID());

        assertEquals(3, retrieved.getDimension().size());
        assertEquals(25.0, retrieved.getDimension().get("length"));
        assertEquals(15.0, retrieved.getDimension().get("width"));
        assertEquals(10.0, retrieved.getDimension().get("height"));
    }

    @Test
    void testFindByID() throws IOException {
        Parcel parcel = new Parcel(5.0, 5.0, 5.0, 100.0, "Small Box");
        repository.addItem(parcel);

        Parcel found = repository.findByID(parcel.getID());

        assertNotNull(found);
        assertEquals(parcel.getID(), found.getID());
        assertEquals("Small Box", found.getType());
    }

    @Test
    void testFindByIDNotFound() throws IOException {
        Parcel found = repository.findByID(999);
        assertNull(found);
    }

    @Test
    void testFindAll() throws IOException {
        Parcel parcel1 = new Parcel(10.0, 10.0, 10.0, 500.0, "Type1");
        Parcel parcel2 = new Parcel(20.0, 20.0, 20.0, 1000.0, "Type2");
        Parcel parcel3 = new Parcel(30.0, 30.0, 30.0, 1500.0, "Type3");

        repository.addItem(parcel1);
        repository.addItem(parcel2);
        repository.addItem(parcel3);

        List<Parcel> all = repository.findAll();

        assertEquals(3, all.size());
        assertEquals(1, all.get(0).getID().intValue());
        assertEquals(2, all.get(1).getID().intValue());
        assertEquals(3, all.get(2).getID().intValue());
    }

    @Test
    void testUpdateParcel() throws IOException {
        Parcel parcel = new Parcel(10.0, 10.0, 10.0, 500.0, "Original");
        repository.addItem(parcel);

        parcel.setWeight(750.0);
        parcel.setType("Updated");
        parcel.setStatus(ParcelStatus.Registered);
        repository.update(parcel);

        Parcel updated = repository.findByID(parcel.getID());
        assertEquals(750.0, updated.getWeight());
        assertEquals("Updated", updated.getType());
        assertEquals(ParcelStatus.Registered, updated.getStatus());
    }

    @Test
    void testDeleteParcel() throws IOException {
        Parcel parcel = new Parcel(5.0, 5.0, 5.0, 200.0, "To Delete");
        repository.addItem(parcel);

        boolean deleted = repository.delete(parcel.getID());

        assertTrue(deleted);
        assertNull(repository.findByID(parcel.getID()));
    }

    @Test
    void testDeleteNonExistent() throws IOException {
        boolean deleted = repository.delete(999);
        assertFalse(deleted);
    }

    @Test
    void testGetLastID() throws IOException {
        // Empty repository
        assertNull(repository.getLastID());

        Parcel parcel1 = new Parcel(10.0, 10.0, 10.0, 500.0, "First");
        Parcel parcel2 = new Parcel(20.0, 20.0, 20.0, 1000.0, "Second");

        repository.addItem(parcel1);
        repository.addItem(parcel2);

        assertEquals(2, repository.getLastID().intValue());
    }

    @Test
    void testSequentialIDGeneration() throws IOException {
        for (int i = 1; i <= 10; i++) {
            Parcel parcel = new Parcel(i * 1.0, i * 1.0, i * 1.0, i * 100.0, "Parcel" + i);
            repository.addItem(parcel);
            assertEquals(i, parcel.getID().intValue());
        }

        assertEquals(10, repository.getLastID().intValue());
        assertEquals(10, repository.findAll().size());
    }

    // Test XML format as well
    @Test
    void testXMLFormat() throws IOException {
        Path dataDir = tempDir.resolve("data_xml");
        Files.createDirectories(dataDir);

        Path xmlFile = dataDir.resolve("parcel.xml");
        Files.write(xmlFile, "<?xml version=\"1.0\" encoding=\"UTF-8\"?><ArrayList/>".getBytes());

        ParcelRepository xmlRepository = new ParcelRepository(xmlFile.toString(), false);

        Parcel parcel = new Parcel(10.0, 5.0, 3.0, 500.0, "XML Test");
        xmlRepository.addItem(parcel);

        assertNotNull(parcel.getID());
        
        Parcel found = xmlRepository.findByID(parcel.getID());
        assertNotNull(found);
        assertEquals("XML Test", found.getType());
    }
}
