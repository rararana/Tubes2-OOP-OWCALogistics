package com.labpro;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.repository.ParcelRepository;
import com.labpro.service.RepositoryManager;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ParcelPopupController implements Initializable {

    @FXML private Label headerLabel;
    @FXML private GridPane headerGrid;
    @FXML private ScrollPane parcelsScrollPane;
    @FXML private VBox parcelsContainer;
    @FXML private GridPane totalGrid;
    @FXML private Label totalWeightLabel;
    @FXML private Label noDataLabel;

    private Shipment shipment;
    private ParcelRepository parcelRepo;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        parcelRepo = RepositoryManager.getInstance().getParcelRepository();
    }

    public void setShipmentData(Shipment shipment) {
        this.shipment = shipment;
        loadParcelData();
    }

    private void loadParcelData() {
        if (shipment == null) {
            showNoData();
            return;
        }

        // Clear previous data
        parcelsContainer.getChildren().clear();

        // Get parcel IDs from shipment
        List<Integer> parcelIds = shipment.getParcels();

        if (parcelIds == null || parcelIds.isEmpty()) {
            showNoData();
            return;
        }

        double totalWeight = 0;
        boolean hasData = false;

        // Load each parcel
        for (Integer parcelId : parcelIds) {
            try {
                Parcel parcel = parcelRepo.findByID(parcelId);
                if (parcel != null) {
                    GridPane parcelRow = createParcelRow(parcel);
                    parcelsContainer.getChildren().add(parcelRow);
                    totalWeight += parcel.getWeight();
                    hasData = true;
                } else {
                    // If parcel not found, show ID with unknown weight
                    GridPane parcelRow = createParcelRowWithId(parcelId, "Unknown");
                    parcelsContainer.getChildren().add(parcelRow);
                    hasData = true;
                }
            } catch (IOException e) {
                System.err.println("Error fetching parcel " + parcelId + ": " + e.getMessage());
                GridPane parcelRow = createParcelRowWithId(parcelId, "Error");
                parcelsContainer.getChildren().add(parcelRow);
                hasData = true;
            }
        }

        if (hasData) {
            // Update total weight
            totalWeightLabel.setText(String.format("%.2f gram", totalWeight));

            // Show scrollable content and total
            parcelsScrollPane.setVisible(true);
            totalGrid.setVisible(true);
            noDataLabel.setVisible(false);
        } else {
            showNoData();
        }
    }

    private void showNoData() {
        parcelsScrollPane.setVisible(false);
        totalGrid.setVisible(false);
        noDataLabel.setVisible(true);
        totalWeightLabel.setText("0 gram");
    }

    private GridPane createParcelRow(Parcel parcel) {
        GridPane rowGrid = new GridPane();
        rowGrid.setHgap(20);
        rowGrid.setStyle("-fx-padding: 8; -fx-background-color: white; -fx-border-width: 0 0 1 0; -fx-border-color: #dee2e6;");

        Label idLabel = new Label(parcel.getID().toString());
        Label weightLabel = new Label(String.format("%.2f gram", parcel.getWeight()));
        idLabel.setStyle("-fx-text-fill: #495057;");
        weightLabel.setStyle("-fx-text-fill: #495057;");

        rowGrid.add(idLabel, 0, 0);
        rowGrid.add(weightLabel, 1, 0);

        // Set column constraints
        javafx.scene.layout.ColumnConstraints col1 = new javafx.scene.layout.ColumnConstraints();
        javafx.scene.layout.ColumnConstraints col2 = new javafx.scene.layout.ColumnConstraints();
        col1.setPercentWidth(50);
        col2.setPercentWidth(50);
        rowGrid.getColumnConstraints().addAll(col1, col2);

        // Add hover effect
        rowGrid.setOnMouseEntered(e ->
                rowGrid.setStyle("-fx-padding: 8; -fx-background-color: #f8f9fa; -fx-border-width: 0 0 1 0; -fx-border-color: #dee2e6;"));
        rowGrid.setOnMouseExited(e ->
                rowGrid.setStyle("-fx-padding: 8; -fx-background-color: white; -fx-border-width: 0 0 1 0; -fx-border-color: #dee2e6;"));

        return rowGrid;
    }

    private GridPane createParcelRowWithId(Integer parcelId, String weightText) {
        GridPane rowGrid = new GridPane();
        rowGrid.setHgap(20);
        rowGrid.setStyle("-fx-padding: 8; -fx-background-color: white; -fx-border-width: 0 0 1 0; -fx-border-color: #dee2e6;");

        Label idLabel = new Label(parcelId.toString());
        Label weightLabel = new Label(weightText);
        idLabel.setStyle("-fx-text-fill: #495057;");
        weightLabel.setStyle("-fx-text-fill: #6c757d; -fx-font-style: italic;");

        rowGrid.add(idLabel, 0, 0);
        rowGrid.add(weightLabel, 1, 0);

        // Set column constraints
        javafx.scene.layout.ColumnConstraints col1 = new javafx.scene.layout.ColumnConstraints();
        javafx.scene.layout.ColumnConstraints col2 = new javafx.scene.layout.ColumnConstraints();
        col1.setPercentWidth(50);
        col2.setPercentWidth(50);
        rowGrid.getColumnConstraints().addAll(col1, col2);

        // Add hover effect
        rowGrid.setOnMouseEntered(e ->
                rowGrid.setStyle("-fx-padding: 8; -fx-background-color: #f8f9fa; -fx-border-width: 0 0 1 0; -fx-border-color: #dee2e6;"));
        rowGrid.setOnMouseExited(e ->
                rowGrid.setStyle("-fx-padding: 8; -fx-background-color: white; -fx-border-width: 0 0 1 0; -fx-border-color: #dee2e6;"));

        return rowGrid;
    }
}