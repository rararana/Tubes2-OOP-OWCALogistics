package com.labpro.plugin;

import com.labpro.model.Courier;
import com.labpro.model.Shipment;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.RepositoryManager;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class Tester extends Application {
    ShipmentRepository shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();
    CourierRepository courierRepo = RepositoryManager.getInstance().getCourierRepository();

    @Override
    public void start(Stage primaryStage) throws IOException {
        List<Courier> data = courierRepo.findAll();

        List<Shipment> data2 = shipmentRepo.findAll();

        for (Shipment s : data2) {
            System.out.println(s.toString());
        }



        // Layout
        VBox root = new VBox(10);
        PluginLoader.loadPluginsFromJar("target/courier-app-1.0-SNAPSHOT.jar");
        File jarFile = new File("target/courier-app-1.0-SNAPSHOT.jar");
        System.out.println("Loading from JAR: " + jarFile.getAbsolutePath());
        List<Plugin> plugins = PluginLoader.getAllPlugins();
        for (Plugin p : plugins) {
            System.out.println("Loaded plugin: " + p.getName());
            root.getChildren().add(p.getWidget()); // add to UI
        }

        // kita udh tau plugins[0] is courier report
        if (plugins.get(0) instanceof ReportCourierPlugin) {
            ReportCourierPlugin courierPlugin = (ReportCourierPlugin) plugins.get(0);
            courierPlugin.setDataSupplier(() -> data);
        }

        // kita udh tau plugins[1] is shipment report
        if (plugins.get(1) instanceof ReportShipmentPlugin) {
            ReportShipmentPlugin courierPlugin = (ReportShipmentPlugin) plugins.get(1);
            courierPlugin.setDataSupplier(() -> data2);
        }



        System.out.println("DEBUGGG");

        // Scene setup
        Scene scene = new Scene(root, 400, 200);
        primaryStage.setTitle("Courier Report Test");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
