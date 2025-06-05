package com.labpro.plugin;

import com.labpro.model.Courier;
import com.labpro.model.Shipment;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ShipmentRepository;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class Tester extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        CourierRepository courierRepo = new CourierRepository();
        List<Courier> data = courierRepo.findAll();

        ShipmentRepository shipmentRepo = new ShipmentRepository();
        List<Shipment> data2 = shipmentRepo.findAll();

        for (Shipment s : data2) {
            System.out.println(s.toString());
        }

        // Create TabPane for different sections
        TabPane tabPane = new TabPane();

        // ===== REPORTS TAB =====
        Tab reportsTab = new Tab("Reports");
        reportsTab.setClosable(false);
        VBox reportsRoot = new VBox(10);
        reportsRoot.setPadding(new Insets(10));

        // Load report plugins from JAR
        List<Plugin> plugins = PluginLoader.loadPluginsFromJar("target/courier-app-1.0-SNAPSHOT.jar");
        File jarFile = new File("target/courier-app-1.0-SNAPSHOT.jar");
        System.out.println("Loading from JAR: " + jarFile.getAbsolutePath());

        for (Plugin p : plugins) {
            System.out.println("Loaded plugin: " + p.getName());
            reportsRoot.getChildren().add(p.getWidget());
        }

        if (plugins.size() > 0 && plugins.get(0) instanceof ReportCourierPlugin) {
            ReportCourierPlugin courierPlugin = (ReportCourierPlugin) plugins.get(0);
            courierPlugin.setDataSupplier(() -> data);
        }

        if (plugins.size() > 1 && plugins.get(1) instanceof ReportShipmentPlugin) {
            ReportShipmentPlugin shipmentPlugin = (ReportShipmentPlugin) plugins.get(1);
            shipmentPlugin.setDataSupplier(() -> data2);
        }

        reportsTab.setContent(new ScrollPane(reportsRoot));

        // ===== ANALYTICS TAB =====
        Tab analyticsTab = new Tab("Analytics");
        analyticsTab.setClosable(false);

        // Create analytics plugins
        List<Plugin> analyticsPlugins = new ArrayList<>();
        try {
            // Shipment Analytics
            analyticsPlugins.add(new ShipmentStatusAnalyticsPlugin());
            analyticsPlugins.add(new ShipmentTypeAnalyticsPlugin());

            // Parcel Analytics
            analyticsPlugins.add(new ParcelStatusAnalyticsPlugin());
            analyticsPlugins.add(new ParcelTypeAnalyticsPlugin());

        } catch (IOException e) {
            System.err.println("Error loading analytics plugins: " + e.getMessage());
        }

        GridPane analyticsGrid = new GridPane();
        analyticsGrid.setHgap(15);
        analyticsGrid.setVgap(15);
        analyticsGrid.setPadding(new Insets(10));

        int row = 0, col = 0;
        for (Plugin analyticsPlugin : analyticsPlugins) {
            System.out.println("Loaded analytics: " + analyticsPlugin.getName());
            analyticsGrid.add(analyticsPlugin.getWidget(), col, row);

            col++;
            if (col >= 2) {
                col = 0;
                row++;
            }
        }

        ScrollPane analyticsScrollPane = new ScrollPane(analyticsGrid);
        analyticsScrollPane.setFitToWidth(true);
        analyticsScrollPane.setFitToHeight(true);
        analyticsTab.setContent(analyticsScrollPane);

        tabPane.getTabs().addAll(reportsTab, analyticsTab);

        Scene scene = new Scene(tabPane, 1200, 800);
        primaryStage.setTitle("Delivora - Reports & Analytics");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}