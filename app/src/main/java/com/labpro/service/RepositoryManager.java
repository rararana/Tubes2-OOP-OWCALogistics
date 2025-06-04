package com.labpro.service;

import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;

public class RepositoryManager {
    private static final RepositoryManager INSTANCE = new RepositoryManager();
    private final CourierRepository courierRepository = new CourierRepository();
    private final ParcelRepository parcelRepository = new ParcelRepository();
    private final ShipmentRepository shipmentRepository = new ShipmentRepository();

    public RepositoryManager() { }

    public static RepositoryManager getInstance() { return INSTANCE; }

    public CourierRepository getCourierRepository() { return courierRepository; }

    public ParcelRepository getParcelRepository() { return parcelRepository; }

    public ShipmentRepository getshShipmentRepository() { return shipmentRepository; }
}
