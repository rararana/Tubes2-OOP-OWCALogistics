package com.labpro.plugin;
import java.io.IOException;

import com.labpro.enums.Status;
import com.labpro.model.Shipment;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.RepositoryManager;

import javafx.scene.Node;

public class ShipmentStatusAnalyticsPlugin implements Plugin {
    private final AnalyticsPlugin<Shipment, Status> genericPlugin;
    ShipmentRepository repo = RepositoryManager.getInstance().getShipmentRepository();

    public ShipmentStatusAnalyticsPlugin() throws IOException {

        this.genericPlugin = new AnalyticsPlugin<>(
                "Shipment Status Overview",
                "Analytics Plugin - Shipment Status Distribution",
                () -> {
                    try {
                        return repo.findAll();
                    } catch (IOException e) {
                        return new java.util.ArrayList<>();
                    }
                },
                Shipment::getCurrStatus,
                Status::getString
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
