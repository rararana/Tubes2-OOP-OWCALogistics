package com.labpro.service;

import com.labpro.model.Shipment;
import com.labpro.model.DomesticShipment;
import com.labpro.model.InternationalShipment;
import com.labpro.model.SearchCriteria;
import com.labpro.enums.Status;
import java.util.*;
import java.util.stream.Collectors;

public class ShipmentSearcherImpl<T extends Shipment> implements ShipmentSearcher<T> {
    private final List<T> shipments;

    public ShipmentSearcherImpl(List<T> shipments) {
        this.shipments = shipments;
    }

    @Override
    public Collection<? extends T> search(SearchCriteria criteria) {
        return shipments.stream()
                .filter(s -> matchesCriteria(s, criteria))
                .collect(Collectors.toList());
    }

    private boolean matchesCriteria(T shipment, SearchCriteria criteria) {
        // If all criteria are null/empty, return all shipments
        if (isEmptyCriteria(criteria)) {
            return true;
        }

        boolean matches = true;

        // Keyword search - search in multiple fields
        if (criteria.getKeyword() != null && !criteria.getKeyword().trim().isEmpty()) {
            matches &= matchesKeyword(shipment, criteria.getKeyword());
        }

        // Type filter (All, Domestic, International)
        if (criteria.getType() != null && !criteria.getType().equalsIgnoreCase("All")) {
            matches &= matchesType(shipment, criteria.getType());
        }

        // Status filter
        if (criteria.getStatus() != null) {
            matches &= matchesStatus(shipment, criteria.getStatus());
        }

        // Tax code filter (only for international shipments)
        if (criteria.getTaxCode() != null && !criteria.getTaxCode().trim().isEmpty()) {
            matches &= matchesTaxCode(shipment, criteria.getTaxCode());
        }

        return matches;
    }

    private boolean isEmptyCriteria(SearchCriteria criteria) {
        return (criteria.getKeyword() == null || criteria.getKeyword().trim().isEmpty()) &&
                (criteria.getType() == null || criteria.getType().equalsIgnoreCase("All")) &&
                (criteria.getStatus() == null) &&
                (criteria.getTaxCode() == null || criteria.getTaxCode().trim().isEmpty());
    }

    private boolean matchesKeyword(T shipment, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }

        String lowerKeyword = keyword.toLowerCase().trim();

        // Search in multiple fields (excluding phone numbers)
        return containsIgnoreCase(String.valueOf(shipment.getID()), lowerKeyword) ||
                containsIgnoreCase(shipment.getDestination(), lowerKeyword) ||
                containsIgnoreCase(shipment.getSenderName(), lowerKeyword) ||
                containsIgnoreCase(shipment.getReceiverName(), lowerKeyword) ||
                containsIgnoreCase(shipment.getReceiptNumber(), lowerKeyword) ||
                matchesAdditionalFields(shipment, lowerKeyword);
    }

    private boolean matchesAdditionalFields(T shipment, String lowerKeyword) {
        // You can add more fields to search here, like notes, comments, etc.
        // For now, we'll check if it's international and search customs info
        if (shipment instanceof InternationalShipment) {
            InternationalShipment international = (InternationalShipment) shipment;
            if (international.getCustomsInfo() != null) {
                return containsIgnoreCase(international.getCustomsInfo().getTaxCode(), lowerKeyword) ||
                        containsIgnoreCase(international.getCustomsInfo().getDocumentPath(), lowerKeyword);
            }
        }
        return false;
    }

    private boolean matchesType(T shipment, String type) {
        if (type == null || type.equalsIgnoreCase("All")) {
            return true;
        }

        if (type.equalsIgnoreCase("Domestic")) {
            return shipment instanceof DomesticShipment;
        } else if (type.equalsIgnoreCase("International")) {
            return shipment instanceof InternationalShipment;
        }

        return true; // Default to true for unknown types
    }

    private boolean matchesStatus(T shipment, Status status) {
        if (status == null) {
            return true;
        }

        return shipment.getCurrStatus() != null && shipment.getCurrStatus().equals(status);
    }

    private boolean matchesTaxCode(T shipment, String taxCode) {
        if (taxCode == null || taxCode.trim().isEmpty()) {
            return true;
        }

        // Tax code is only relevant for international shipments
        if (shipment instanceof InternationalShipment) {
            InternationalShipment international = (InternationalShipment) shipment;
            if (international.getCustomsInfo() != null) {
                String actualTaxCode = international.getCustomsInfo().getTaxCode();
                return actualTaxCode != null &&
                        actualTaxCode.toLowerCase().contains(taxCode.toLowerCase().trim());
            }
        }

        // If searching for tax code but shipment is domestic, don't match
        return false;
    }

    private boolean containsIgnoreCase(String text, String keyword) {
        if (text == null || keyword == null) {
            return false;
        }
        return text.toLowerCase().contains(keyword);
    }
}