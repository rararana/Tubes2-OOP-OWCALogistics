package com.labpro.plugin;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public class AnalyticsPlugin<T, K> implements Plugin {
    private final String title;
    private final String description;
    private final Supplier<List<T>> dataSupplier;
    private final Function<T, K> categoryExtractor;
    private final Function<K, String> categoryDisplayName;

    public AnalyticsPlugin(String title,
                                  String description,
                                  Supplier<List<T>> dataSupplier,
                                  Function<T, K> categoryExtractor,
                                  Function<K, String> categoryDisplayName) {
        this.title = title;
        this.description = description;
        this.dataSupplier = dataSupplier;
        this.categoryExtractor = categoryExtractor;
        this.categoryDisplayName = categoryDisplayName;
    }

    @Override
    public String getName() {
        return title;
    }

    @Override
    public Node getWidget() {
        List<T> data = dataSupplier.get();
        Map<K, Long> categoryCounts = new HashMap<>();

        // Count occurrences of each category
        for (T item : data) {
            K category = categoryExtractor.apply(item);
            categoryCounts.put(category, categoryCounts.getOrDefault(category, 0L) + 1);
        }

        long total = data.size();
        javafx.collections.ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();

        for (Map.Entry<K, Long> entry : categoryCounts.entrySet()) {
            K category = entry.getKey();
            long count = entry.getValue();
            if (count == 0) continue; // skip empty categories

            double percent = (count * 100.0) / total;
            String displayName = categoryDisplayName.apply(category);
            PieChart.Data data_point = new PieChart.Data(displayName, count);
            chartData.add(data_point);

            // Tooltip showing percentage + description
            Tooltip tooltip = new Tooltip(
                    String.format("%s: %d item(s) (%.1f%%)",
                            displayName,
                            count,
                            percent
                    )
            );
            tooltip.setShowDelay(Duration.millis(100));

            // Delay installation until chart is rendered
            data_point.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    Tooltip.install(newNode, tooltip);
                }
            });
        }

        PieChart pieChart = new PieChart(chartData);
        pieChart.setTitle(title);

        VBox container = new VBox(10, new Text(description), pieChart);
        return container;
    }
}