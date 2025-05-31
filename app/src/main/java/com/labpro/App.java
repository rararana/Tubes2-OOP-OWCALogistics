package com.labpro;

import com.labpro.enums.Status;
import javafx.application.Application;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Rectangle2D;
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

import java.awt.*;
import java.io.IOException;

public class App extends Application {
    Stage window;
    Scene scene1, scene2;
    Label label3;
    TableView<Shipment> shipmentTable;

    @Override
    public void start(Stage primaryStage) throws Exception {
        window = primaryStage;

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double width = screenBounds.getWidth()*0.99;
        double height = screenBounds.getHeight()*0.96;

        window.setMinWidth(1000);
        window.setMinHeight(600);
        // window.setFullScreen(true);
        // window.setFullScreenExitHint("Press ESC to exit fullscreen");

        window.setOnCloseRequest(e -> {
            e.consume();
            closeProgram();
        });

        TableColumn<Shipment, Integer> idcol = new TableColumn<>("ID");
        idcol.setMinWidth(100);
        idcol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Shipment, String> destcol = new TableColumn<>("Destination");
        destcol.setMinWidth(150);
        destcol.setCellValueFactory(new PropertyValueFactory<>("destination"));
        TableColumn<Shipment, Status> statcol = new TableColumn<>("Status");
        statcol.setMinWidth(150);
        statcol.setCellValueFactory(new PropertyValueFactory<>("currStatus"));

        shipmentTable = new TableView<>();
        shipmentTable.setItems(getShipment());
        shipmentTable.getColumns().addAll(idcol, destcol, statcol);

        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll("All", "Domestic", "International");
        filter.setValue("All");
        filter.setOnAction(e -> System.out.println(filter.getValue()));

        CheckBox parcel1 = new CheckBox("Parcel 1");
        CheckBox parcel2 = new CheckBox("Parcel 2");

        TextField username = new TextField();
        username.setPromptText("Enter your username...");
        Label label1 = new Label("Login Page");
        Button button1 = new Button("Login");
        button1.setOnAction(e -> {
            label3.setText("Hello, "+username.getText());
            username.clear();
            NotificationBox.display("Successfully logged in!");
            window.setScene(scene2);
        } );
        Label label2 = new Label("Overview");
        Button button2 = new Button("Back");
        button2.setOnAction(e -> {
            window.setScene(scene1);
        } );

        TextField shipmentName = new TextField();
        shipmentName.setPromptText("Enter your shipment name...");
        Button button3 = new Button("Add Shipment");
        button3.setOnAction(e -> {
            boolean result = ConfirmationBox.display("Save this shipment?", "Yes", "No");
            System.out.println(result);
            //handleChoiceBox(filter);
            handleCheckbox(parcel1, parcel2);
        });

        // SCENE 1 - LOGIN PAGE
        VBox layout1 = new VBox(10);
        layout1.getChildren().addAll(label1, username, button1);
        scene1 = new Scene(layout1, width, height);
        window.setScene(scene1);

        // SCENE 2 - OVERVIEW PAGE
        VBox layout2 = new VBox(10);
        label3 = new Label();
        layout2.getChildren().addAll(label3, label2, button2, filter, shipmentName, parcel1, parcel2, button3, shipmentTable);
        scene2 = new Scene(layout2, width, height);

        window.show();
    }

    private void closeProgram(){
        boolean answer = ConfirmationBox.display("Close the application?", "Yes", "No");
        if(answer) window.close();
    }

    private void handleCheckbox(CheckBox box1, CheckBox box2){
        String message = "Shipment for parcel ";
        if(box1.isSelected()) message += box1.getText() + ' ';
        if(box2.isSelected()) message += box2.getText() + ' ';
        System.out.println(message);
    }

    private ObservableList<Shipment> getShipment(){
        try {
            ShipmentRepository shipmentRepo = new ShipmentRepository();
            return shipmentRepo.findAll();
        } catch (IOException exception) {
            System.out.println(exception.getMessage());
            return FXCollections.observableArrayList();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}