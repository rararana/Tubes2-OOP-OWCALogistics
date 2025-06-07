package com.labpro.service;

import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;

public class RepositoryManager {
    private String baseFilePath = "data/"; // default
    private static final RepositoryManager currentInstance = new RepositoryManager();

    private CourierRepository courierRepository;
    private ParcelRepository parcelRepository;
    private ShipmentRepository shipmentRepository;
    private boolean isJson = true;

    private RepositoryManager() {
        regenerateRepositories();
    }

    public static RepositoryManager getInstance() {
        return currentInstance;
    }

    public void setIsJson(boolean b){
        this.isJson = b;
        regenerateRepositories();
    }

    public void setBaseFilePath(String path) {
        if (path == null || path.isEmpty()) return;
        if (!path.endsWith("/")) path += "/"; 
        this.baseFilePath = path;
        regenerateRepositories();
    }

    private void regenerateRepositories() {
        if (isJson){
            this.courierRepository = new CourierRepository(baseFilePath + "courier.json");
            this.parcelRepository = new ParcelRepository(baseFilePath + "parcel.json");
            this.shipmentRepository = new ShipmentRepository(baseFilePath + "shipment.json");
            System.out.println("[RepoMgr] Base path now: " + baseFilePath);
        } else {
            this.courierRepository = new CourierRepository(baseFilePath + "courier.xml");
            this.parcelRepository = new ParcelRepository(baseFilePath + "parcel.xml");
            this.shipmentRepository = new ShipmentRepository(baseFilePath + "shipment.xml");
            System.out.println("[RepoMgr] Base path now: " + baseFilePath);
        }
    }

    public CourierRepository getCourierRepository() {
        return courierRepository;
    }

    public ParcelRepository getParcelRepository() {
        return parcelRepository;
    }

    public ShipmentRepository getShipmentRepository() {
        return shipmentRepository;
    }
}
