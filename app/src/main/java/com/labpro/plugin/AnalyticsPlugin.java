package com.labpro.plugin;

import com.labpro.model.Shipment;
import com.labpro.enums.Status;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;

public class AnalyticsPlugin implements Plugin {
    private final List<Shipment> shipments;

    public AnalyticsPlugin(List<Shipment> shipments) {
        this.shipments = shipments;
    }

    @Override
    public String getName() {
        return "Shipment Status Analytics";
    }

    @Override
    public Node getWidget() {
        long successCount = shipments.stream()
                .filter(s -> s.getCurrStatus() == Status.Arrived)
                .count();

        long failedCount = shipments.stream()
                .filter(s -> s.getCurrStatus() == Status.Failed)
                .count();

        PieChart pieChart = new PieChart(FXCollections.observableArrayList(
            new PieChart.Data("Success", successCount),
            new PieChart.Data("Failed", failedCount)
        ));

        pieChart.setTitle("Shipment Status Overview");

        VBox container = new VBox(new Text("Analytics Plugin - Shipment Status"), pieChart);
        container.setSpacing(10);
        return container;
    }
}
