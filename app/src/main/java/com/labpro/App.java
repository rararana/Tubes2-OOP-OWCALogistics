package com.labpro;

import com.labpro.enums.Status;
import com.labpro.plugin.PluginLoader;
import com.labpro.util.DataStore;
import javafx.application.Application;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

import com.labpro.model.Shipment;
import com.labpro.repository.ShipmentRepository;
import java.io.IOException;
import java.util.List;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
        primaryStage.setTitle("Login");

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double width = screenBounds.getWidth()*0.99;
        double height = screenBounds.getHeight()*0.96;

        DataStore.readPlugins();
        PluginLoader.getPluginPaths().forEach(System.out::println);


        primaryStage.setScene(new Scene(root, width, height));
        primaryStage.show();

        primaryStage.setOnCloseRequest(event -> {
            try {
                DataStore.writePlugins();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}