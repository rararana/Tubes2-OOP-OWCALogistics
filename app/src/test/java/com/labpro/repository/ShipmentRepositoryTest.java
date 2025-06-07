package com.labpro.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.labpro.model.CustomsInfo;
import com.labpro.model.DomesticShipment;
import com.labpro.model.InternationalShipment;
import com.labpro.model.Shipment;

public class ShipmentRepositoryTest {

    @TempDir
    Path tempDir;

    private ShipmentRepository repository;

    @BeforeEach
    void setUp() throws IOException {
        Path dataDir = tempDir.resolve("data");
        Files.createDirectories(dataDir);

        Path jsonFile = dataDir.resolve("shipment.json");
        Files.write(jsonFile, "[]".getBytes());

        // Updated constructor - (filepath, isJson)
        repository = new ShipmentRepository(jsonFile.toString(), true);
    }

    @Test
    void testReceiptNumberGeneration() throws IOException {
        DomesticShipment shipment1 = new DomesticShipment("Jakarta", "Sender1", "081234567890", "Receiver1", "089876543210");
        DomesticShipment shipment2 = new DomesticShipment("Bandung", "Sender2", "081111111111", "Receiver2", "082222222222");

        repository.addItem(shipment1);
        repository.addItem(shipment2);

        assertEquals("LM00001", shipment1.getReceiptNumber());
        assertEquals("LM00002", shipment2.getReceiptNumber());
        assertEquals(1, shipment1.getID().intValue());
        assertEquals(2, shipment2.getID().intValue());
    }

    @Test
    void testReceiptNumberPadding() throws IOException {
        for (int i = 1; i <= 15; i++) {
            DomesticShipment shipment = new DomesticShipment("Dest" + i, "Sender" + i,
                    "0811111111" + i, "Receiver" + i, "0822222222" + i);
            repository.addItem(shipment);
        }

        DomesticShipment lastShipment = new DomesticShipment("Last", "LastSender", "081999999999", "LastReceiver", "089888888888");
        repository.addItem(lastShipment);

        assertEquals("LM00016", lastShipment.getReceiptNumber());
        assertEquals(16, lastShipment.getID().intValue());
    }

    @Test
    void testDomesticShipmentCRUD() throws IOException {
        DomesticShipment shipment = new DomesticShipment("Test Destination", "Test Sender", "081234567890", "Test Receiver", "089876543210");

        // Test Add
        repository.addItem(shipment);
        assertNotNull(shipment.getID());
        assertTrue(shipment.getReceiptNumber().startsWith("LM"));
        assertEquals("domestic", shipment.getType());

        // Test Find
        Shipment found = repository.findByID(shipment.getID());
        assertNotNull(found);
        assertTrue(found instanceof DomesticShipment);
        assertEquals("Test Destination", found.getDestination());

        // Test Update
        found.setDestination("Updated Destination");
        repository.update(found);

        Shipment updated = repository.findByID(shipment.getID());
        assertEquals("Updated Destination", updated.getDestination());

        // Test FindAll
        List<Shipment> all = repository.findAll();
        assertEquals(1, all.size());
    }

    @Test
    void testInternationalShipmentCRUD() throws IOException {
        CustomsInfo customsInfo = new CustomsInfo("TAX123", "/path/to/customs.pdf");
        InternationalShipment shipment = new InternationalShipment("Singapore", "Int Sender", "081111111111",
                "Int Receiver", "082222222222", customsInfo);

        // Test Add
        repository.addItem(shipment);
        assertNotNull(shipment.getID());
        assertTrue(shipment.getReceiptNumber().startsWith("LM"));
        assertEquals("international", shipment.getType());

        // Test Find
        Shipment found = repository.findByID(shipment.getID());
        assertNotNull(found);
        assertTrue(found instanceof InternationalShipment);

        InternationalShipment intlFound = (InternationalShipment) found;
        assertEquals("Singapore", intlFound.getDestination());
        assertEquals("TAX123", intlFound.getCustomsInfo().getTaxCode());
        assertEquals("/path/to/customs.pdf", intlFound.getCustomsInfo().getDocumentPath());
    }

    @Test
    void testMixedShipmentTypes() throws IOException {
        DomesticShipment domestic = new DomesticShipment("Jakarta", "Dom Sender", "081111111111", "Dom Receiver", "082222222222");
        InternationalShipment international = new InternationalShipment("Malaysia", "Int Sender", "083333333333",
                "Int Receiver", "084444444444",
                new CustomsInfo("TAX456", "/docs/customs.pdf"));

        repository.addItem(domestic);
        repository.addItem(international);

        assertEquals("LM00001", domestic.getReceiptNumber());
        assertEquals("LM00002", international.getReceiptNumber());

        List<Shipment> all = repository.findAll();
        assertEquals(2, all.size());

        Shipment first = repository.findByID(1);
        Shipment second = repository.findByID(2);

        assertTrue(first instanceof DomesticShipment);
        assertTrue(second instanceof InternationalShipment);
    }

    @Test
    void testDeleteShipment() throws IOException {
        DomesticShipment shipment = new DomesticShipment("To Delete", "Sender", "081111111111", "Receiver", "082222222222");
        repository.addItem(shipment);

        boolean deleted = repository.delete(shipment.getID());

        assertTrue(deleted);
        assertNull(repository.findByID(shipment.getID()));
    }

    @Test
    void testFindByIDNotFound() throws IOException {
        Shipment found = repository.findByID(999);
        assertNull(found);
    }

    // Test XML format as well
    @Test
    void testXMLFormat() throws IOException {
        Path dataDir = tempDir.resolve("data_xml");
        Files.createDirectories(dataDir);

        Path xmlFile = dataDir.resolve("shipment.xml");
        Files.write(xmlFile, "<?xml version=\"1.0\" encoding=\"UTF-8\"?><ArrayList/>".getBytes());

        ShipmentRepository xmlRepository = new ShipmentRepository(xmlFile.toString(), false);

        DomesticShipment shipment = new DomesticShipment("XML Test", "Sender", "081111111111", "Receiver", "082222222222");
        xmlRepository.addItem(shipment);

        assertNotNull(shipment.getID());
        assertTrue(shipment.getReceiptNumber().startsWith("LM"));
        
        Shipment found = xmlRepository.findByID(shipment.getID());
        assertNotNull(found);
        assertEquals("XML Test", found.getDestination());
    }
}