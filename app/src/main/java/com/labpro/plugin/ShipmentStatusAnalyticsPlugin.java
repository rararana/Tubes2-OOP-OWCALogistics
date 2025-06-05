package com.labpro.plugin;
import com.labpro.enums.Status;
import com.labpro.model.Shipment;
import com.labpro.repository.ShipmentRepository;
import javafx.scene.Node;
import java.io.IOException;

public class ShipmentStatusAnalyticsPlugin implements Plugin {
    private final AnalyticsPlugin<Shipment, Status> genericPlugin;

    public ShipmentStatusAnalyticsPlugin() throws IOException {
        ShipmentRepository repo = new ShipmentRepository();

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
