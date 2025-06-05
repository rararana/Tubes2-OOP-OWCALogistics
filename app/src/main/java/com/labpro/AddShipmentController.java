package com.labpro;

import com.labpro.enums.ParcelStatus;
import com.labpro.model.*;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import javafx.animation.FadeTransition;
import java.util.Set;
import java.util.HashSet;
import javafx.collections.ListChangeListener;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;

public class AddShipmentController implements Initializable {

    // Navigation Menu Items
    @FXML private HBox overviewMenuItem;
    @FXML private HBox shipmentMenuItem;
    @FXML private HBox courierMenuItem;
    @FXML private HBox parcelMenuItem;
    @FXML private HBox settingsMenuItem;
    @FXML private HBox logoutMenuItem;

    // Form Fields
    @FXML private TextField destinationField;
    @FXML private TextField senderNameField;
    @FXML private TextField senderContactField;
    @FXML private TextField recipientNameField;
    @FXML private TextField recipientContactField;
    @FXML private ComboBox<String> typeComboBox;

    // International Shipment Fields
    @FXML private VBox customsInfoSection;
    @FXML private TextField taxCodeField;
    @FXML private TextField documentPathField;
    @FXML private Button browseDocumentBtn;

    // Parcel Table
    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, Boolean> selectColumn;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> dimensionColumn;
    @FXML private TableColumn<Parcel, String> weightColumn;
    @FXML private TableColumn<Parcel, String> parcelTypeColumn;

    private Set<Integer> selectedParcelIds = new HashSet<>();
    private boolean isUpdatingSelection = false;

    // Pagination - Fixed field names to match FXML
    @FXML private Label parcelPageLabel;
    @FXML private Button parcelPrevBtn;
    @FXML private Button parcelNextBtn;

    // Action Buttons
    @FXML private Button cancelBtn;
    @FXML private Button saveBtn;
    @FXML private Button avatarBtn;

    // Data and Pagination
    private ObservableList<Parcel> parcelData;
    private List<Parcel> allParcels;
    private int currentPage = 1;
    private final int itemsPerPage = 5;
    private int totalPages = 1;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        selectedParcelIds = new HashSet<>();
        setupTable();
        setupTypeComboBox();
        loadData();
        updatePagination();
        loadCurrentPageData();
    }

    private void setupTypeComboBox() {
        // Add listener to show/hide customs information section
        typeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("international".equals(newVal)) {
                customsInfoSection.setVisible(true);
                customsInfoSection.setManaged(true);
            } else {
                customsInfoSection.setVisible(false);
                customsInfoSection.setManaged(false);
            }
        });
    }

    private void setupTable() {
        // Setup checkbox column dengan proper binding
        selectColumn.setCellValueFactory(cellData -> {
            Integer parcelId = cellData.getValue().getID();
            BooleanProperty selected = new SimpleBooleanProperty(selectedParcelIds.contains(parcelId));

            // Add listener untuk update selection ketika checkbox berubah
            selected.addListener((obs, oldVal, newVal) -> {
                if (!isUpdatingSelection) {
                    if (newVal) {
                        selectedParcelIds.add(parcelId);
                        System.out.println("Added parcel ID: " + parcelId + " to selection");
                    } else {
                        selectedParcelIds.remove(parcelId);
                        System.out.println("Removed parcel ID: " + parcelId + " from selection");
                    }
                    System.out.println("Total selected parcels: " + selectedParcelIds.size());
                }
            });

            return selected;
        });

        selectColumn.setCellFactory(CheckBoxTableCell.forTableColumn(selectColumn));
        selectColumn.setEditable(true);
        selectColumn.setSortable(false);

        // Setup kolom lainnya
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("iD"));
        dimensionColumn.setCellValueFactory(cellData -> {
            Map<String, Double> dim = cellData.getValue().getDimension();
            if (dim != null) {
                String dimensionStr = String.format("%.1f x %.1f x %.1f cm",
                        dim.get("length"), dim.get("width"), dim.get("height"));
                return new SimpleStringProperty(dimensionStr);
            }
            return new SimpleStringProperty("N/A");
        });
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        parcelTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        // Make table editable for checkboxes
        parcelTable.setEditable(true);

        // Initialize data lists
        allParcels = new ArrayList<>();
        parcelData = FXCollections.observableArrayList();
        parcelTable.setItems(parcelData);
    }

    private void clearForm() {
        destinationField.clear();
        senderNameField.clear();
        senderContactField.clear();
        recipientNameField.clear();
        recipientContactField.clear();
        typeComboBox.setValue(null);
        taxCodeField.clear();
        documentPathField.clear();

        // Clear all selections
        selectedParcelIds.clear();

        // Reset to first page
        currentPage = 1;
        updatePagination();
        loadCurrentPageData();
    }

    private void refreshTableView() {
        parcelTable.refresh();
        loadCurrentPageData();
    }

    private void loadData() {
        try {
            ParcelRepository parcelRepo = new ParcelRepository();
            ObservableList<Parcel> repoParcels = parcelRepo.findAll();

            allParcels = new ArrayList<>();
            for(Parcel parcel : repoParcels){
                if(parcel.getStatus() == ParcelStatus.Unregistered){
                    allParcels.add(parcel);
                }
            }

            calculateTotalPages();
            loadCurrentPageData();

        } catch (IOException exception) {
            System.err.println("Error loading parcel data: " + exception.getMessage());
            exception.printStackTrace();
            allParcels = new ArrayList<>();
            parcelData = FXCollections.observableArrayList();
            parcelTable.setItems(parcelData);
        }
    }

    private void navigateToShipment(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/shipment.fxml");

            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            // Setelah loader.load()
            ShipmentController controller = loader.getController();
            if (controller != null) {
                controller.refreshData(); // atau controller.loadData()
            }

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene shipmentScene = new Scene(root, width, height);
            currentStage.setScene(shipmentScene);
            currentStage.setTitle("Delivora");

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to shipment page");

        } catch (IOException e) {
            e.printStackTrace();
            //showAlert("Navigation Error", "Gagal memuat halaman: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            //showAlert("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    private void calculateTotalPages() {
        totalPages = (int) Math.ceil((double) allParcels.size() / itemsPerPage);
        if (totalPages == 0) totalPages = 1;
    }

    private void loadCurrentPageData() {
        isUpdatingSelection = true;
        parcelData.clear();

        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, allParcels.size());

        for (int i = startIndex; i < endIndex; i++) {
            parcelData.add(allParcels.get(i));
        }

        parcelTable.refresh();
        isUpdatingSelection = false;
    }

    // Navigation Event Handlers
    @FXML
    private void handleOverviewClick(MouseEvent event) {
        System.out.println("Overview clicked");
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        System.out.println("Shipment clicked");
        navigateToShipment(event);
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        System.out.println("Parcel clicked");
    }

    @FXML
    private void handleSettingsClick(MouseEvent event) {
        System.out.println("Settings clicked");
    }

    @FXML
    private void handleLogoutClick(MouseEvent event) {
        System.out.println("Logout clicked");
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("You will be redirected to the login page.");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Stage stage = (Stage) logoutMenuItem.getScene().getWindow();
            stage.close();
        }
    }

    // Browse Document Handler
    @FXML
    private void handleBrowseDocument() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Document");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        Stage stage = (Stage) browseDocumentBtn.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            documentPathField.setText(selectedFile.getAbsolutePath());
        }
    }

    private void updatePagination() {
        if (parcelPageLabel != null) {
            parcelPageLabel.setText(currentPage + " of " + totalPages);
        }
        if (parcelPrevBtn != null) {
            parcelPrevBtn.setDisable(currentPage <= 1);
        }
        if (parcelNextBtn != null) {
            parcelNextBtn.setDisable(currentPage >= totalPages);
        }
    }

    @FXML
    private void handleParcelPrevious() {
        if (currentPage > 1) {
            currentPage--;
            updatePagination();
            loadCurrentPageData();
            System.out.println("Previous page: " + currentPage);
        }
    }

    @FXML
    private void handleParcelNext() {
        if (currentPage < totalPages) {
            currentPage++;
            updatePagination();
            loadCurrentPageData();
            System.out.println("Next page: " + currentPage);
        }
    }

    @FXML
    private void handleCancel() {
        System.out.println("Cancel clicked");
        clearForm();
    }

    @FXML
    private void handleSave(MouseEvent event) {
        System.out.println("Save clicked - Starting save process");

        // Validate form fields
        String destination = destinationField.getText();
        String senderName = senderNameField.getText();
        String senderContact = senderContactField.getText();
        String recipientName = recipientNameField.getText();
        String recipientContact = recipientContactField.getText();
        String type = typeComboBox.getValue();

        // Check if all required fields are filled
        if (destination != null && !destination.trim().isEmpty() &&
                senderName != null && !senderName.trim().isEmpty() &&
                senderContact != null && !senderContact.trim().isEmpty() &&
                recipientName != null && !recipientName.trim().isEmpty() &&
                recipientContact != null && !recipientContact.trim().isEmpty() &&
                type != null && !type.trim().isEmpty() &&
                !selectedParcelIds.isEmpty()) {

            try {
                System.out.println("Creating shipment with:");
                System.out.println("- Destination: " + destination);
                System.out.println("- Type: " + type);
                System.out.println("- Sender: " + senderName + " (" + senderContact + ")");
                System.out.println("- Recipient: " + recipientName + " (" + recipientContact + ")");
                System.out.println("- Selected parcels: " + selectedParcelIds.size());

                // Create shipment repository
                ShipmentRepository shipmentRepo = new ShipmentRepository();
                Shipment newShipment;

                if("international".equals(type)){
                    // For international shipments, get customs info
                    String taxCode = taxCodeField.getText() != null ? taxCodeField.getText() : "";
                    String documentPath = documentPathField.getText() != null ? documentPathField.getText() : "";
                    newShipment = new InternationalShipment(destination, senderName, senderContact,
                            recipientName, recipientContact,
                            new CustomsInfo(taxCode, documentPath));
                } else {
                    newShipment = new DomesticShipment(destination, senderName, senderContact,
                            recipientName, recipientContact);
                }

                // Set parcels and update date
                List<Integer> parcelIds = new ArrayList<>(selectedParcelIds);
                newShipment.setParcels(parcelIds);
                newShipment.setUpdateDate();

                // Save shipment to repository
                shipmentRepo.addItem(newShipment);
                System.out.println("Shipment saved successfully with ID: " + newShipment.getID());

                // Update parcel status to Registered
                ParcelRepository parcelRepo = new ParcelRepository();
                int successfulUpdates = 0;

                for (Integer parcelId : selectedParcelIds) {
                    try {
                        Parcel parcel = parcelRepo.findByID(parcelId);
                        if (parcel != null) {
                            parcel.setStatus(ParcelStatus.Registered);
                            parcelRepo.update(parcel);
                            successfulUpdates++;
                            System.out.println("Updated parcel " + parcelId + " status to Registered");
                        } else {
                            System.err.println("Parcel not found: " + parcelId);
                        }
                    } catch (Exception e) {
                        System.err.println("Error updating parcel " + parcelId + ": " + e.getMessage());
                    }
                }

                System.out.println("Successfully updated " + successfulUpdates + "/" + selectedParcelIds.size() + " parcels");

                // Show success message
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Success");
                successAlert.setHeaderText("Shipment Created Successfully");
                successAlert.setContentText("Shipment ID: " + newShipment.getID() +
                        "\nDestination: " + destination +
                        "\nType: " + type +
                        "\nParcels included: " + selectedParcelIds.size() +
                        "\nParcels updated: " + successfulUpdates);
                successAlert.showAndWait();

                // Clear form and reload data
                clearForm();
                loadData();

                // Navigate to shipment page
                Platform.runLater(() -> {
                    try {
                        Thread.sleep(200); // Tunggu file tersimpan
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                    navigateToShipment(event);
                });

            } catch (Exception e) {
                System.err.println("Exception during save: " + e.getMessage());
                e.printStackTrace();

                // Show error dialog
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Save Error");
                errorAlert.setHeaderText("Failed to create shipment");
                errorAlert.setContentText("An error occurred while saving: " + e.getMessage());
                errorAlert.showAndWait();
            }

        } else {
            // Show validation error
            StringBuilder missingFields = new StringBuilder("Please fill in the following required fields:\n");

            if (destination == null || destination.trim().isEmpty()) {
                missingFields.append("- Destination\n");
            }
            if (type == null || type.trim().isEmpty()) {
                missingFields.append("- Type\n");
            }
            if (senderName == null || senderName.trim().isEmpty()) {
                missingFields.append("- Sender Name\n");
            }
            if (senderContact == null || senderContact.trim().isEmpty()) {
                missingFields.append("- Sender Contact\n");
            }
            if (recipientName == null || recipientName.trim().isEmpty()) {
                missingFields.append("- Recipient Name\n");
            }
            if (recipientContact == null || recipientContact.trim().isEmpty()) {
                missingFields.append("- Recipient Contact\n");
            }
            if (selectedParcelIds.isEmpty()) {
                missingFields.append("- Select at least one parcel\n");
            }

            Alert validationAlert = new Alert(Alert.AlertType.WARNING);
            validationAlert.setTitle("Incomplete Information");
            validationAlert.setHeaderText("Missing Required Fields");
            validationAlert.setContentText(missingFields.toString());
            validationAlert.showAndWait();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}