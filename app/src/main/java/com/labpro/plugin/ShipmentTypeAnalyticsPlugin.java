package com.labpro.plugin;
import java.io.IOException;

import com.labpro.model.DomesticShipment;
import com.labpro.model.Shipment;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.RepositoryManager;

import javafx.scene.Node;

public class ShipmentTypeAnalyticsPlugin implements Plugin {
    private final AnalyticsPlugin<Shipment, String> genericPlugin;
    ShipmentRepository repo = RepositoryManager.getInstance().getShipmentRepository();

    public ShipmentTypeAnalyticsPlugin() throws IOException {

        this.genericPlugin = new AnalyticsPlugin<>(
                "Shipment Type Overview",
                "Analytics Plugin - Domestic vs International Shipments",
                () -> {
                    try {
                        return repo.findAll();
                    } catch (IOException e) {
                        return new java.util.ArrayList<>();
                    }
                },
                shipment -> shipment instanceof DomesticShipment ? "Domestic" : "International",
                type -> type
        );
    }

    @Override
    public String getName() {
        return genericPlugin.getName();
    }

    @Override
    public Node getWidget() {
        return genericPlugin.getWidget();
    }
}