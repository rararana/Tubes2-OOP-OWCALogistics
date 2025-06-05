package com.labpro.plugin;
import com.labpro.model.Shipment;
import com.labpro.model.DomesticShipment;
import com.labpro.repository.ShipmentRepository;
import javafx.scene.Node;
import java.io.IOException;

public class ShipmentTypeAnalyticsPlugin implements Plugin {
    private final AnalyticsPlugin<Shipment, String> genericPlugin;

    public ShipmentTypeAnalyticsPlugin() throws IOException {
        ShipmentRepository repo = new ShipmentRepository();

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