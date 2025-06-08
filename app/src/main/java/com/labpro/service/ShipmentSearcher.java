package com.labpro.service;

import com.labpro.model.SearchCriteria;
import com.labpro.model.Shipment;
import java.util.*;

public interface ShipmentSearcher<T extends Shipment> {
    Collection<? extends T> search(SearchCriteria criteria);
}