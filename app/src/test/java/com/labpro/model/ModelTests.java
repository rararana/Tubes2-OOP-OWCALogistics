package com.labpro.model;

import com.labpro.enums.Gender;
import com.labpro.enums.Role;
import com.labpro.enums.Status;
import com.labpro.enums.ParcelStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ModelTests {

    @Test
    void testCourierModel() {
        LocalDate birthDate = LocalDate.of(1990, 5, 15);

        Courier courier = new Courier("John Doe", Gender.Man, "photo.jpg", birthDate);

        assertEquals("John Doe", courier.getCourierName());
        assertEquals(Gender.Man, courier.getGender());
        assertEquals("photo.jpg", courier.getPhoto());
        assertEquals(birthDate, courier.getBirthDate());
        assertFalse(courier.getDeleted());

        courier.setCourierName("Jane Smith");
        courier.setGender(Gender.Woman);
        courier.setPhoto("newphoto.jpg");
        courier.setBirthDate(LocalDate.of(1995, 12, 25));
        courier.setDeleted(true);

        assertEquals("Jane Smith", courier.getCourierName());
        assertEquals(Gender.Woman, courier.getGender());
        assertEquals("newphoto.jpg", courier.getPhoto());
        assertEquals(LocalDate.of(1995, 12, 25), courier.getBirthDate());
        assertTrue(courier.getDeleted());

        Courier defaultCourier = new Courier();
        assertNotNull(defaultCourier);
        assertNull(defaultCourier.getCourierName());

        Courier copiedCourier = new Courier(courier);
        assertEquals(courier.getID(), copiedCourier.getID());
        assertEquals(courier.getCourierName(), copiedCourier.getCourierName());
        assertEquals(courier.getGender(), copiedCourier.getGender());
    }

    @Test
    void testParcelModel() {
        Parcel parcel = new Parcel(10.5, 8.3, 5.2, 1500.0, "electronics");

        assertEquals(10.5, parcel.getLength());
        assertEquals(8.3, parcel.getWidth());
        assertEquals(5.2, parcel.getHeight());
        assertEquals(1500.0, parcel.getWeight());
        assertEquals("electronics", parcel.getType());
        assertEquals(ParcelStatus.Unregistered, parcel.getStatus());

        Map<String, Double> dimensions = parcel.getDimension();
        assertNotNull(dimensions);
        assertEquals(3, dimensions.size());
        assertEquals(10.5, dimensions.get("length"));
        assertEquals(8.3, dimensions.get("width"));
        assertEquals(5.2, dimensions.get("height"));

        parcel.setID(456);
        parcel.setLength(12.0);
        parcel.setWidth(9.0);
        parcel.setHeight(6.0);
        parcel.setWeight(2000.0);
        parcel.setType("books");
        parcel.setStatus(ParcelStatus.Registered);

        assertEquals(456, parcel.getID().intValue());
        assertEquals(12.0, parcel.getLength());
        assertEquals(9.0, parcel.getWidth());
        assertEquals(6.0, parcel.getHeight());
        assertEquals(2000.0, parcel.getWeight());
        assertEquals("books", parcel.getType());
        assertEquals(ParcelStatus.Registered, parcel.getStatus());

        Map<String, Double> updatedDimensions = parcel.getDimension();
        assertEquals(12.0, updatedDimensions.get("length"));
        assertEquals(9.0, updatedDimensions.get("width"));
        assertEquals(6.0, updatedDimensions.get("height"));
    }

    @Test
    void testUserModel() {
        User adminUser = new User(Role.Admin);
        assertEquals(Role.Admin, adminUser.getRole());
        assertNull(adminUser.getCourier());

        Courier courier = new Courier("Test Courier", Gender.Man, "test.jpg", LocalDate.of(1990, 1, 1));
        User courierUser = new User(Role.Courier, courier);
        assertEquals(Role.Courier, courierUser.getRole());
        assertEquals(courier, courierUser.getCourier());

        User nullCourierUser = new User(Role.Admin, null);
        assertEquals(Role.Admin, nullCourierUser.getRole());
        assertNull(nullCourierUser.getCourier());
    }

    @Test
    void testCustomsInfoModel() {
        CustomsInfo customsInfo = new CustomsInfo("TAX001", "/docs/customs.pdf");

        assertEquals("TAX001", customsInfo.getTaxCode());
        assertEquals("/docs/customs.pdf", customsInfo.getDocumentPath());

        customsInfo.setTaxCode("TAX002");
        customsInfo.setDocumentPath("/docs/updated.pdf");

        assertEquals("TAX002", customsInfo.getTaxCode());
        assertEquals("/docs/updated.pdf", customsInfo.getDocumentPath());

        CustomsInfo nullCustomsInfo = new CustomsInfo(null, null);
        assertNull(nullCustomsInfo.getTaxCode());
        assertNull(nullCustomsInfo.getDocumentPath());

        CustomsInfo emptyCustomsInfo = new CustomsInfo("", "");
        assertEquals("", emptyCustomsInfo.getTaxCode());
        assertEquals("", emptyCustomsInfo.getDocumentPath());
    }

    @Test
    void testSearchCriteriaModel() {
        SearchCriteria criteria = new SearchCriteria("keyword", "domestic", Status.Sent, "TAX123");

        assertEquals("keyword", criteria.getKeyword());
        assertEquals("domestic", criteria.getType());
        assertEquals(Status.Sent, criteria.getStatus());
        assertEquals("TAX123", criteria.getTaxCode());

        criteria.setKeyword("newkeyword");
        criteria.setType("international");
        criteria.setStatus(Status.Arrived);
        criteria.setTaxCode("TAX456");

        assertEquals("newkeyword", criteria.getKeyword());
        assertEquals("international", criteria.getType());
        assertEquals(Status.Arrived, criteria.getStatus());
        assertEquals("TAX456", criteria.getTaxCode());

        SearchCriteria nullCriteria = new SearchCriteria(null, null, null, null);
        assertNull(nullCriteria.getKeyword());
        assertNull(nullCriteria.getType());
        assertNull(nullCriteria.getStatus());
        assertNull(nullCriteria.getTaxCode());
    }

    @Test
    void testDomesticShipmentModel() {
        DomesticShipment shipment = new DomesticShipment("Jakarta", "Sender", "081111111111", "Receiver", "082222222222");

        assertEquals("Jakarta", shipment.getDestination());
        assertEquals("Sender", shipment.getSenderName());
        assertEquals("081111111111", shipment.getSenderTelp());
        assertEquals("Receiver", shipment.getReceiverName());
        assertEquals("082222222222", shipment.getReceiverTelp());
        assertEquals("domestic", shipment.getType());
        assertEquals(Status.WaitingConfirm, shipment.getCurrStatus());
        assertNotNull(shipment.getParcels());
        assertTrue(shipment.getParcels().isEmpty());

        shipment.setID(789);
        shipment.setDestination("Bandung");
        shipment.setSenderName("New Sender");
        shipment.setSenderTelp("083333333333");
        shipment.setReceiverName("New Receiver");
        shipment.setReceiverTelp("084444444444");
        shipment.setCurrStatus(Status.Sent);

        assertEquals(789, shipment.getID().intValue());
        assertEquals("Bandung", shipment.getDestination());
        assertEquals("New Sender", shipment.getSenderName());
        assertEquals("083333333333", shipment.getSenderTelp());
        assertEquals("New Receiver", shipment.getReceiverName());
        assertEquals("084444444444", shipment.getReceiverTelp());
        assertEquals(Status.Sent, shipment.getCurrStatus());

        shipment.addIDParcel(101);
        shipment.addIDParcel(102);
        assertEquals(2, shipment.getParcels().size());
        assertTrue(shipment.getParcels().contains(101));
        assertTrue(shipment.getParcels().contains(102));

        List<Integer> newParcels = Arrays.asList(201, 202, 203);
        shipment.setParcels(newParcels);
        assertEquals(3, shipment.getParcels().size());
        assertTrue(shipment.getParcels().contains(201));
        assertTrue(shipment.getParcels().contains(202));
        assertTrue(shipment.getParcels().contains(203));

        LocalDateTime beforeUpdate = LocalDateTime.now();
        shipment.setUpdateDate();
        LocalDateTime afterUpdate = LocalDateTime.now();

        assertNotNull(shipment.getUpdateDate());
        assertTrue(shipment.getUpdateDate().isAfter(beforeUpdate.minusSeconds(1)));
        assertTrue(shipment.getUpdateDate().isBefore(afterUpdate.plusSeconds(1)));
    }

    @Test
    void testInternationalShipmentModel() {
        CustomsInfo customsInfo = new CustomsInfo("TAX789", "/docs/intl.pdf");

        InternationalShipment shipment = new InternationalShipment("Singapore", "IntlSender", "085555555555",
                "IntlReceiver", "086666666666", customsInfo);

        assertEquals("Singapore", shipment.getDestination());
        assertEquals("IntlSender", shipment.getSenderName());
        assertEquals("085555555555", shipment.getSenderTelp());
        assertEquals("IntlReceiver", shipment.getReceiverName());
        assertEquals("086666666666", shipment.getReceiverTelp());
        assertEquals("international", shipment.getType());
        assertEquals(customsInfo, shipment.getCustomsInfo());
        assertEquals("TAX789", shipment.getCustomsInfo().getTaxCode());
        assertEquals("/docs/intl.pdf", shipment.getCustomsInfo().getDocumentPath());

        CustomsInfo newCustomsInfo = new CustomsInfo("TAX999", "/docs/new.pdf");
        shipment.setCustomsInfo(newCustomsInfo);
        assertEquals(newCustomsInfo, shipment.getCustomsInfo());
        assertEquals("TAX999", shipment.getCustomsInfo().getTaxCode());
        assertEquals("/docs/new.pdf", shipment.getCustomsInfo().getDocumentPath());

        shipment.setCustomsInfo(null);
        assertNull(shipment.getCustomsInfo());
    }

    @Test
    void testShipmentBasicMethods() {
        DomesticShipment shipment = new DomesticShipment("Test", "S", "081111111111", "R", "082222222222");

        assertEquals("Test", shipment.getDestination());
        assertEquals("S", shipment.getSenderName());
        assertEquals("081111111111", shipment.getSenderTelp());
        assertEquals("R", shipment.getReceiverName());
        assertEquals("082222222222", shipment.getReceiverTelp());
        assertEquals("domestic", shipment.getType());

        shipment.setReceiptNumber("LM12345");
        assertEquals("LM12345", shipment.getReceiptNumber());

        shipment.setIdc(42);
        assertEquals(42, shipment.getIdc());

        shipment.setID(999);
        assertEquals(999, shipment.getID().intValue());
    }

    @Test
    void testEdgeCasesAndNullHandling() {
        Courier courier = new Courier();
        courier.setCourierName(null);
        courier.setPhoto("");
        courier.setBirthDate(null);

        assertNull(courier.getCourierName());
        assertEquals("", courier.getPhoto());
        assertNull(courier.getBirthDate());

        Parcel parcel = new Parcel(0.0, 0.0, 0.0, 0.0, "");
        assertEquals(0.0, parcel.getLength());
        assertEquals(0.0, parcel.getWidth());
        assertEquals(0.0, parcel.getHeight());
        assertEquals(0.0, parcel.getWeight());
        assertEquals("", parcel.getType());

        parcel.setLength(-5.0);
        parcel.setWidth(-3.0);
        parcel.setHeight(-2.0);
        parcel.setWeight(-100.0);

        assertEquals(-5.0, parcel.getLength());
        assertEquals(-3.0, parcel.getWidth());
        assertEquals(-2.0, parcel.getHeight());
        assertEquals(-100.0, parcel.getWeight());

        DomesticShipment shipment = new DomesticShipment("", "", "", "", "");
        assertEquals("", shipment.getDestination());
        assertEquals("", shipment.getSenderName());

        shipment.setParcels(new ArrayList<>());
        assertTrue(shipment.getParcels().isEmpty());

        shipment.setParcels(null);
    }

    @Test
    void testModelValidation() {
        DomesticShipment shipment = new DomesticShipment("Dest", "Sender", "123", "Receiver", "456");
        assertEquals("123", shipment.getSenderTelp());
        assertEquals("456", shipment.getReceiverTelp());

        String longString = "A".repeat(1000);
        shipment.setDestination(longString);
        assertEquals(longString, shipment.getDestination());

        String specialChars = "!@#$%^&*()";
        shipment.setSenderName(specialChars);
        assertEquals(specialChars, shipment.getSenderName());

        Parcel parcel = new Parcel(1.0, 1.0, 1.0, 1.0, "type-with-dashes_and_underscores");
        assertEquals("type-with-dashes_and_underscores", parcel.getType());
    }
}