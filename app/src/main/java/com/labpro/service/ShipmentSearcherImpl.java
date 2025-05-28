package com.labpro.service;

import com.labpro.model.Shipment;
import com.labpro.model.DomesticShipment;
import com.labpro.model.InternationalShipment;
import com.labpro.model.SearchCriteria;
import com.labpro.repository.ShipmentRepository;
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

    private boolean matchesCriteria(T s, SearchCriteria criteria) {
        boolean matches = true;

        if (criteria.getKeyword() != null && !criteria.getKeyword().isEmpty()) {
            String keyword = criteria.getKeyword().toLowerCase();
            matches &= s.getDestination().toLowerCase().contains(keyword)
                    || String.valueOf(s.getId()).contains(keyword)
                    || s.getSenderName().toLowerCase().contains(keyword)
                    || s.getReceiverName().toLowerCase().contains(keyword);
        }

        if (criteria.getType() != null && !criteria.getType().equalsIgnoreCase("All")) {
            if (criteria.getType().equalsIgnoreCase("Domestic") && !(s instanceof DomesticShipment)) {
                matches = false;
            } else if (criteria.getType().equalsIgnoreCase("International") && !(s instanceof InternationalShipment)) {
                matches = false;
            }
        }

        if (criteria.getStatus() != null) {
            matches &= s.getCurrStatus().equals(criteria.getStatus());
        }

        if (criteria.getTaxCode() != null && !criteria.getTaxCode().isEmpty()) {
            if (s instanceof InternationalShipment) {
                InternationalShipment international = (InternationalShipment) s;
                String actualTaxCode = international.getCustomsInfo().getTaxCode();
                matches &= actualTaxCode != null && actualTaxCode.contains(criteria.getTaxCode());
            } else {
                matches = false;
            }
        }

        return matches;
    }
}
