package com.labpro.controller;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import com.labpro.model.Shipment;
import com.labpro.plugin.AnalyticsPlugin;
import com.labpro.plugin.Plugin;
import com.labpro.repository.ShipmentRepository;

import java.io.IOException;
import java.util.List;

public class Dashboard {

    @FXML
    private VBox pluginContainer;

    public void initialize() {
        try {
            ShipmentRepository shipmentRepo = new ShipmentRepository();
            List<Shipment> shipments = shipmentRepo.findAll();
            Plugin analytics = new AnalyticsPlugin(shipments);
            pluginContainer.getChildren().add(analytics.getWidget());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
