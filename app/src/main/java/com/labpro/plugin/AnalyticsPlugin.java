package com.labpro.plugin;

import com.labpro.enums.Status;
import com.labpro.model.Shipment;
import com.labpro.plugin.Plugin;
import com.labpro.repository.ShipmentRepository;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class AnalyticsPlugin implements Plugin {
    private final List<Shipment> shipments;

    public AnalyticsPlugin() throws IOException {
        ShipmentRepository repo = new ShipmentRepository();
        this.shipments = repo.findAll();
    }

    @Override
    public String getName() {
        return "Shipment Status Analytics";
    }

    @Override
    public Node getWidget() {
        Map<Status, Long> statusCounts = new EnumMap<>(Status.class);

        // Initialize all statuses to 0
        for (Status status : Status.values()) {
            statusCounts.put(status, 0L);
        }

        // Count actual statuses from data
        for (Shipment shipment : shipments) {
            Status status = shipment.getCurrStatus();
            statusCounts.put(status, statusCounts.getOrDefault(status, 0L) + 1);
        }

        long total = shipments.size();
        javafx.collections.ObservableList<PieChart.Data> chartData = FXCollections.<PieChart.Data>observableArrayList();

        for (Map.Entry<Status, Long> entry : statusCounts.entrySet()) {
            Status status = entry.getKey();
            long count = entry.getValue();
            if (count == 0) continue; // skip empty categories

            double percent = (count * 100.0) / total;
            PieChart.Data data = new PieChart.Data(status.getString(), count);
            chartData.add(data);

            // Tooltip showing percentage + description
            Tooltip tooltip = new Tooltip(
                    String.format("%s: %d shipment(s) (%.1f%%)\n",
                            status.getString(),
                            count,
                            percent
                    )
            );
            tooltip.setShowDelay(Duration.millis(100));

            // Delay installation until chart is rendered
            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    Tooltip.install(newNode, tooltip);
                }
            });
        }

        PieChart pieChart = new PieChart(chartData);
        pieChart.setTitle("Shipment Status Overview");

        VBox container = new VBox(10, new Text("Analytics Plugin - Shipment Status"), pieChart);
        return container;
    }
}
