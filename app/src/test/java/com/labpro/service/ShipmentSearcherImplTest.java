package com.labpro.service;

import com.labpro.model.*;
import com.labpro.enums.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class ShipmentSearcherImplTest {

    private List<Shipment> testShipments;
    private ShipmentSearcherImpl<Shipment> searcher;

    @BeforeEach
    void setUp() {
        DomesticShipment domestic1 = new DomesticShipment("Jakarta", "John Doe", "081234567890", "Jane Smith", "089876543210");
        domestic1.setID(1);
        domestic1.setReceiptNumber("LM00001");
        domestic1.setCurrStatus(Status.WaitingConfirm);

        DomesticShipment domestic2 = new DomesticShipment("Bandung", "Bob Wilson", "081111111111", "Alice Brown", "082222222222");
        domestic2.setID(2);
        domestic2.setReceiptNumber("LM00002");
        domestic2.setCurrStatus(Status.Sent);

        InternationalShipment international1 = new InternationalShipment("Singapore", "Charlie Davis", "083333333333",
                "Diana Prince", "084444444444", new CustomsInfo("TAX001", "/docs/customs1.pdf"));
        international1.setID(3);
        international1.setReceiptNumber("LM00003");
        international1.setCurrStatus(Status.Arrived);

        InternationalShipment international2 = new InternationalShipment("Malaysia", "Eve Adams", "085555555555",
                "Frank Castle", "086666666666", new CustomsInfo("TAX002", "/docs/customs2.pdf"));
        international2.setID(4);
        international2.setReceiptNumber("LM00004");
        international2.setCurrStatus(Status.WaitingConfirm);

        testShipments = Arrays.asList(domestic1, domestic2, international1, international2);
        searcher = new ShipmentSearcherImpl<>(testShipments);
    }

    @Test
    void testSearchByKeyword_SenderName() {
        SearchCriteria criteria = new SearchCriteria("John", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals("John Doe", result.getSenderName());
        assertEquals("Jakarta", result.getDestination());
    }

    @Test
    void testSearchByKeyword_ReceiverName() {
        SearchCriteria criteria = new SearchCriteria("Alice", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals("Alice Brown", result.getReceiverName());
        assertEquals("Bob Wilson", result.getSenderName());
    }

    @Test
    void testSearchByKeyword_Destination() {
        SearchCriteria criteria = new SearchCriteria("Jakarta", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals("Jakarta", result.getDestination());
        assertEquals("John Doe", result.getSenderName());
    }

    @Test
    void testSearchByKeyword_ReceiptNumber() {
        SearchCriteria criteria = new SearchCriteria("LM00003", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals("LM00003", result.getReceiptNumber());
        assertTrue(result instanceof InternationalShipment);
    }

    @Test
    void testSearchByKeyword_ID() {
        SearchCriteria criteria = new SearchCriteria("2", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals(2, result.getID().intValue());
        assertEquals("Bandung", result.getDestination());
    }

    @Test
    void testSearchByKeyword_CaseInsensitive() {
        SearchCriteria criteria = new SearchCriteria("john", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals("John Doe", result.getSenderName());
    }

    @Test
    void testSearchByKeyword_PartialMatch() {
        SearchCriteria criteria = new SearchCriteria("Char", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals("Charlie Davis", result.getSenderName());
    }

    @Test
    void testSearchByType_Domestic() {
        SearchCriteria criteria = new SearchCriteria(null, "Domestic", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(s -> s instanceof DomesticShipment));
        assertTrue(results.stream().anyMatch(s -> s.getDestination().equals("Jakarta")));
        assertTrue(results.stream().anyMatch(s -> s.getDestination().equals("Bandung")));
    }

    @Test
    void testSearchByType_International() {
        SearchCriteria criteria = new SearchCriteria(null, "International", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(s -> s instanceof InternationalShipment));
        assertTrue(results.stream().anyMatch(s -> s.getDestination().equals("Singapore")));
        assertTrue(results.stream().anyMatch(s -> s.getDestination().equals("Malaysia")));
    }

    @Test
    void testSearchByType_All() {
        SearchCriteria criteria = new SearchCriteria(null, "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(4, results.size());
    }

    @Test
    void testSearchByType_CaseInsensitive() {
        SearchCriteria criteria = new SearchCriteria(null, "domestic", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(s -> s instanceof DomesticShipment));
    }

    @Test
    void testSearchByStatus_WaitingConfirm() {
        SearchCriteria criteria = new SearchCriteria(null, "All", Status.WaitingConfirm, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(s -> s.getCurrStatus() == Status.WaitingConfirm));
        assertTrue(results.stream().anyMatch(s -> s.getSenderName().equals("John Doe")));
        assertTrue(results.stream().anyMatch(s -> s.getSenderName().equals("Eve Adams")));
    }

    @Test
    void testSearchByStatus_Sent() {
        SearchCriteria criteria = new SearchCriteria(null, "All", Status.Sent, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals(Status.Sent, result.getCurrStatus());
        assertEquals("Bob Wilson", result.getSenderName());
    }

    @Test
    void testSearchByStatus_Arrived() {
        SearchCriteria criteria = new SearchCriteria(null, "All", Status.Arrived, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals(Status.Arrived, result.getCurrStatus());
        assertEquals("Charlie Davis", result.getSenderName());
    }

    @Test
    void testSearchByTaxCode() {
        SearchCriteria criteria = new SearchCriteria(null, "All", null, "TAX001");

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertTrue(result instanceof InternationalShipment);
        InternationalShipment intlResult = (InternationalShipment) result;
        assertEquals("TAX001", intlResult.getCustomsInfo().getTaxCode());
        assertEquals("Charlie Davis", result.getSenderName());
    }

    @Test
    void testSearchByTaxCode_PartialMatch() {
        SearchCriteria criteria = new SearchCriteria(null, "All", null, "TAX");

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(s -> s instanceof InternationalShipment));
    }

    @Test
    void testSearchByTaxCode_DomesticShipmentsShouldNotMatch() {
        SearchCriteria criteria = new SearchCriteria(null, "All", null, "TAX001");

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        assertFalse(results.stream().anyMatch(s -> s instanceof DomesticShipment));
        assertTrue(results.stream().allMatch(s -> s instanceof InternationalShipment));
    }

    @Test
    void testSearchCombinedCriteria_KeywordAndType() {
        SearchCriteria criteria = new SearchCriteria("Charlie", "International", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals("Charlie Davis", result.getSenderName());
        assertTrue(result instanceof InternationalShipment);
    }

    @Test
    void testSearchCombinedCriteria_TypeAndStatus() {
        SearchCriteria criteria = new SearchCriteria(null, "Domestic", Status.WaitingConfirm, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertTrue(result instanceof DomesticShipment);
        assertEquals(Status.WaitingConfirm, result.getCurrStatus());
        assertEquals("John Doe", result.getSenderName());
    }

    @Test
    void testSearchCombinedCriteria_AllFields() {
        SearchCriteria criteria = new SearchCriteria("Charlie", "International", Status.Arrived, "TAX001");

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertEquals("Charlie Davis", result.getSenderName());
        assertTrue(result instanceof InternationalShipment);
        assertEquals(Status.Arrived, result.getCurrStatus());

        InternationalShipment intlResult = (InternationalShipment) result;
        assertEquals("TAX001", intlResult.getCustomsInfo().getTaxCode());
    }

    @Test
    void testSearchEmptyCriteria() {
        SearchCriteria criteria = new SearchCriteria(null, "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(4, results.size());
    }

    @Test
    void testSearchEmptyStringCriteria() {
        SearchCriteria criteria = new SearchCriteria("", "", null, "");

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(4, results.size());
    }

    @Test
    void testSearchNoResults() {
        SearchCriteria criteria = new SearchCriteria("NonExistentName", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(0, results.size());
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithWhitespace() {
        SearchCriteria criteria = new SearchCriteria("  John  ", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        assertEquals("John Doe", results.iterator().next().getSenderName());
    }

    @Test
    void testSearchConflictingCriteria() {
        // Search for domestic shipment with international tax code (should return no results)
        SearchCriteria criteria = new SearchCriteria(null, "Domestic", null, "TAX001");

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(0, results.size());
    }

    @Test
    void testSearchInternationalWithoutTaxCode() {
        SearchCriteria criteria = new SearchCriteria(null, "International", null, "NonExistentTax");

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(0, results.size());
    }

    @Test
    void testSearchCustomsInfoDocumentPath() {
        // Test searching by document path in customs info
        SearchCriteria criteria = new SearchCriteria("customs1", "All", null, null);

        Collection<? extends Shipment> results = searcher.search(criteria);

        assertEquals(1, results.size());
        Shipment result = results.iterator().next();
        assertTrue(result instanceof InternationalShipment);
        InternationalShipment intlResult = (InternationalShipment) result;
        assertTrue(intlResult.getCustomsInfo().getDocumentPath().contains("customs1"));
    }
}