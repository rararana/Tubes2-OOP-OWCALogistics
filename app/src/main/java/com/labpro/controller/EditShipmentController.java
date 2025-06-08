package com.labpro.controller;

import com.labpro.enums.ParcelStatus;
import com.labpro.enums.Status;
import com.labpro.model.*;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.Authentication;
import com.labpro.service.RepositoryManager;
import com.labpro.service.SessionManager;
import javafx.animation.FadeTransition;

import java.util.*;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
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
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

public class EditShipmentController implements Initializable {

    // Navigation Menu Items
    @FXML private HBox overviewMenuItem;
    @FXML private HBox shipmentMenuItem;
    @FXML private HBox courierMenuItem;
    @FXML private HBox parcelMenuItem;
    @FXML private HBox settingsMenuItem;
    @FXML private HBox logoutMenuItem;

    @FXML private Label errorLabelSendName;
    @FXML private Label errorLabelSendContact;
    @FXML private Label errorLabelRecName;
    @FXML private Label errorLabelRecContact;

    // Form Fields
    @FXML private TextField destinationField;
    @FXML private TextField senderNameField;
    @FXML private TextField senderContactField;
    @FXML private TextField recipientNameField;
    @FXML private TextField recipientContactField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private ComboBox<String> courierComboBox;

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
    private Set<Integer> originalParcelIds = new HashSet<>();
    private boolean isUpdatingSelection = false;

    private ShipmentRepository shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();
    private ParcelRepository parcelRepo = RepositoryManager.getInstance().getParcelRepository();
    private CourierRepository courierRepo = RepositoryManager.getInstance().getCourierRepository();
    private List<Courier> allCouriers = new ArrayList<>();

    // Pagination
    @FXML private Label parcelPageLabel;
    @FXML private Button parcelPrevBtn;
    @FXML private Button parcelNextBtn;

    // Action Buttons
    @FXML private Button cancelBtn;
    @FXML private Button saveBtn;
    @FXML private Button avatarBtn;
    @FXML private AdminSidebarController sidebarController;

    // Data and Pagination
    private Authentication auth = new Authentication();
    private ObservableList<Parcel> parcelData;
    private List<Parcel> allParcels;
    private int currentPage = 1;
    private final int itemsPerPage = 5;
    private int totalPages = 1;

    // Shipment data
    private Shipment currentShipment;

    public void setEditedShipment(Shipment shipment) {
        System.out.println("setEditedShipment called with shipment id = " + (shipment != null ? shipment.getID() : "null"));
        this.currentShipment = shipment;
        if(currentShipment != null) System.out.println("WOW GAK NULL");
        populateFormWithShipmentData();
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("Initialize called");
        initializeErrorLabels();
        setupTable();
        setupTypeComboBox();
        setupStatusComboBox();
        setupFormFields();
        setupMenuHoverEffects();
        setupTextField();
        setupCourierComboBox();
        loadCourierData();
        if (sidebarController != null) {
            sidebarController.setActiveMenu(AdminSidebarController.ActivePage.SHIPMENT);
        }

        Platform.runLater(() -> {
            loadData();
            updatePagination();
            loadCurrentPageData();

            if (currentShipment != null) {
                populateFormWithShipmentData();
            }
        });
    }

    private void setupMenuHoverEffects() {
        addMenuHoverEffect(overviewMenuItem);
        addMenuHoverEffect(courierMenuItem);
        addMenuHoverEffect(parcelMenuItem);
        addMenuHoverEffect(settingsMenuItem);
        addMenuHoverEffect(logoutMenuItem);
    }

    private void addMenuHoverEffect(HBox menuItem) {
        if (menuItem == null) return;

        menuItem.setOnMouseEntered(e -> {
            if (!menuItem.getStyle().contains("rgba(255,255,255,0.1)")) {
                menuItem.setStyle(menuItem.getStyle() + "; -fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 8;");
            }
        });

        menuItem.setOnMouseExited(e -> {
            if (!menuItem.getStyle().contains("rgba(255,255,255,0.1)")) {
                String style = menuItem.getStyle();
                if (style.contains("; -fx-background-color: rgba(255,255,255,0.05)")) {
                    style = style.replace("; -fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 8;", "");
                    menuItem.setStyle(style);
                }
            }
        });
    }

    private void initializeErrorLabels() {
        errorLabelSendName.setVisible(false);
        errorLabelSendName.setManaged(false);

        errorLabelSendContact.setVisible(false);
        errorLabelSendContact.setManaged(false);

        errorLabelRecName.setVisible(false);
        errorLabelRecName.setManaged(false);

        errorLabelRecContact.setVisible(false);
        errorLabelRecContact.setManaged(false);
    }

    private void setupTextField() {
        senderNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().length() < 3) {
                showError("Sender name must be at least 3 characters long", "Sender Name");
            } else {
                hideError("Sender Name");
            }
        });

        senderContactField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.trim().matches("\\d*")) { // Allow empty or digits only
                showError("Sender contact must contain only digits (0-9)", "Sender Contact");
            } else if (!newVal.trim().isEmpty() && (newVal.trim().length() < 10 || newVal.trim().length() > 15)) {
                showError("Sender contact must be 10-15 digits long", "Sender Contact");
            } else {
                hideError("Sender Contact");
            }
        });

        recipientNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().length() < 3) {
                showError("Recipient name must be at least 3 characters long", "Recipient Name");
            } else {
                hideError("Recipient Name");
            }
        });

        recipientContactField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.trim().matches("\\d*")) { // Allow empty or digits only
                showError("Recipient contact must contain only digits (0-9)", "Recipient Contact");
            } else if (!newVal.trim().isEmpty() && (newVal.trim().length() < 10 || newVal.trim().length() > 15)) {
                showError("Recipient contact must be 10-15 digits long", "Recipient Contact");
            } else {
                hideError("Recipient Contact");
            }
        });
    }

    private void hideError(String field) {
        Label errorLabel = null;

        switch (field) {
            case "Sender Name":
                errorLabel = errorLabelSendName;
                break;
            case "Sender Contact":
                errorLabel = errorLabelSendContact;
                break;
            case "Recipient Name":
                errorLabel = errorLabelRecName;
                break;
            case "Recipient Contact":
                errorLabel = errorLabelRecContact;
                break;
        }

        if (errorLabel != null && errorLabel.isVisible()) {
            final Label finalErrorLabel = errorLabel;
            FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabel);
            fade.setFromValue(1.0);
            fade.setToValue(0.0);
            fade.setOnFinished(e -> {
                finalErrorLabel.setVisible(false);
                finalErrorLabel.setManaged(false);
            });
            fade.play();
        }
    }

    private void showError(String message, String field) {
        switch (field) {
            case "Sender Name": {
                errorLabelSendName.setText(message);
                errorLabelSendName.setVisible(true);
                errorLabelSendName.setManaged(true);

                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelSendName);
                fade.setFromValue(0.0);
                fade.setToValue(1.0);
                fade.play();
                break;
            }
            case "Sender Contact": {
                errorLabelSendContact.setText(message);
                errorLabelSendContact.setVisible(true);
                errorLabelSendContact.setManaged(true);

                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelSendContact);
                fade.setFromValue(0.0);
                fade.setToValue(1.0);
                fade.play();
                break;
            }
            case "Recipient Name": {
                errorLabelRecName.setText(message);
                errorLabelRecName.setVisible(true);
                errorLabelRecName.setManaged(true);

                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelRecName);
                fade.setFromValue(0.0);
                fade.setToValue(1.0);
                fade.play();
                break;
            }
            default: {
                errorLabelRecContact.setText(message);
                errorLabelRecContact.setVisible(true);
                errorLabelRecContact.setManaged(true);

                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelRecContact);
                fade.setFromValue(0.0);
                fade.setToValue(1.0);
                fade.play();
                break;
            }
        }
    }

    private void setupCourierComboBox() {
        // Add custom cell factory to display courier name and ID
        courierComboBox.setCellFactory(listView -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                }
            }
        });

        // Set button cell to show selected courier properly
        courierComboBox.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select courier name...");
                } else {
                    setText(item);
                }
            }
        });
    }

    // Tambahkan method ini setelah setupCourierComboBox()
    private void loadCourierData() {
        try {
            allCouriers = courierRepo.getAllCouriers();
            ObservableList<String> courierItems = FXCollections.observableArrayList();

            for (Courier courier : allCouriers) {
                // Format: "Name (ID: xxx)"
                String displayText = courier.getCourierName() + " (ID: " + courier.getID() + ")";
                courierItems.add(displayText);
            }

            courierComboBox.setItems(courierItems);
            System.out.println("Loaded " + allCouriers.size() + " couriers");

        } catch (Exception e) {
            System.err.println("Error loading courier data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupFormFields() {
        // Update save button text to match FXML
        saveBtn.setText("Update");
    }

    private void populateFormWithShipmentData() {
        if (currentShipment == null) {
            System.out.println("No shipment data to populate");
            return;
        }

        System.out.println("Populating form with shipment data for ID: " + currentShipment.getID());

        try {
            // Populate basic fields
            destinationField.setText(currentShipment.getDestination() != null ? currentShipment.getDestination() : "");
            senderNameField.setText(currentShipment.getSenderName() != null ? currentShipment.getSenderName() : "");
            senderContactField.setText(currentShipment.getSenderTelp() != null ? currentShipment.getSenderTelp() : "");
            recipientNameField.setText(currentShipment.getReceiverName() != null ? currentShipment.getReceiverName() : "");
            recipientContactField.setText(currentShipment.getReceiverTelp() != null ? currentShipment.getReceiverTelp() : "");

            // Set current status in the dropdown - convert to string
            if (currentShipment.getCurrStatus() != null) {
                statusComboBox.setValue(currentShipment.getCurrStatus().getString());
            }

            if (currentShipment.getIdc() != 0) {
                try {
                    for (String courierDisplayText : courierComboBox.getItems()) {
                        if (courierDisplayText.contains("ID: " + currentShipment.getIdc() + ")")) {
                            courierComboBox.setValue(courierDisplayText);
                            break;
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error setting courier selection: " + e.getMessage());
                }
            }

            // Set shipment type and handle customs info
            if (currentShipment instanceof InternationalShipment) {
                typeComboBox.setValue("international");
                typeComboBox.setDisable(true);

                Platform.runLater(() -> {
                    InternationalShipment intlShipment = (InternationalShipment) currentShipment;
                    CustomsInfo customsInfo = intlShipment.getCustomsInfo();
                    if (customsInfo != null) {
                        taxCodeField.setText(customsInfo.getTaxCode() != null ? customsInfo.getTaxCode() : "");
                        documentPathField.setText(customsInfo.getDocumentPath() != null ? customsInfo.getDocumentPath() : "");
                    }
                });
            } else if (currentShipment instanceof DomesticShipment) {
                typeComboBox.setValue("domestic");
                typeComboBox.setDisable(true);
            }

            // Store original parcel IDs
            originalParcelIds.clear();
            selectedParcelIds.clear();
            if (currentShipment.getParcels() != null) {
                originalParcelIds.addAll(currentShipment.getParcels());
                selectedParcelIds.addAll(currentShipment.getParcels());
            }

            // Refresh table to update checkbox selection
            Platform.runLater(() -> {
                refreshTableView();
            });

            System.out.println("Form populated successfully");

        } catch (Exception e) {
            System.err.println("Error populating form: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupTypeComboBox() {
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

    private void setupStatusComboBox() {
        // Clear existing items
        statusComboBox.getItems().clear();

        // Add status strings to match FXML structure
        statusComboBox.getItems().addAll(
                "Waiting for Confirmation",
                "Processed",
                "Waiting for Courier",
                "Sent",
                "Arrived at Destination",
                "Failed"
        );
    }

    private void setupTable() {
        // Setup checkbox column
        selectColumn.setCellValueFactory(cellData -> {
            Integer parcelId = cellData.getValue().getID();
            BooleanProperty selected = new SimpleBooleanProperty(selectedParcelIds.contains(parcelId));

            selected.addListener((obs, oldVal, newVal) -> {
                if (!isUpdatingSelection) {
                    if (newVal) {
                        selectedParcelIds.add(parcelId);
                        System.out.println("Added parcel ID: " + parcelId);
                    } else {
                        selectedParcelIds.remove(parcelId);
                        System.out.println("Removed parcel ID: " + parcelId);

                        // Reset status if originally in shipment
                        if (originalParcelIds.contains(parcelId)) {
                            resetParcelStatus(parcelId, ParcelStatus.Unregistered);
                        }
                    }
                    System.out.println("Selected parcels: " + selectedParcelIds.size());
                }
            });

            return selected;
        });

        selectColumn.setCellFactory(CheckBoxTableCell.forTableColumn(selectColumn));
        selectColumn.setEditable(true);
        selectColumn.setSortable(false);

        // Setup other columns to match FXML column names
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("iD")); // Note: matches your getter method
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

        parcelTable.setEditable(true);

        allParcels = new ArrayList<>();
        parcelData = FXCollections.observableArrayList();
        parcelTable.setItems(parcelData);
    }

    private void resetParcelStatus(Integer parcelId, ParcelStatus status) {
        try {
            Parcel parcel = parcelRepo.findByID(parcelId);
            if (parcel != null) {
                parcel.setStatus(status);
                parcelRepo.update(parcel);
                System.out.println("Reset parcel " + parcelId + " status to " + status);
            }
        } catch (Exception e) {
            System.err.println("Error resetting parcel status: " + e.getMessage());
        }
    }

    private void refreshTableView() {
        isUpdatingSelection = true;
        parcelTable.refresh();
        isUpdatingSelection = false;
        loadCurrentPageData();
    }

    private void loadData() {
        try {
            ObservableList<Parcel> repoParcels = parcelRepo.findAll();
            allParcels = new ArrayList<>();

            for (Parcel parcel : repoParcels) {
                if (parcel.getStatus() == ParcelStatus.Unregistered) {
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

    // Event Handlers
    @FXML
    private void handleParcelPrevious() {
        if (currentPage > 1) {
            currentPage--;
            updatePagination();
            loadCurrentPageData();
        }
    }

    @FXML
    private void handleParcelNext() {
        if (currentPage < totalPages) {
            currentPage++;
            updatePagination();
            loadCurrentPageData();
        }
    }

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

    @FXML
    private void handleCancel(MouseEvent event) {
        System.out.println("Cancel clicked");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel Confirmation");
        alert.setHeaderText("Are you sure you want to cancel?");
        alert.setContentText("All unsaved changes will be lost.");

        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == yesButton) {
            navigateToPage(event, "shipment.fxml");
        }
    }

    @FXML
    private void handleSave(MouseEvent event) {
        System.out.println("Save clicked - Starting update process");

        if (!validateForm()) {
            return;
        }

        try {
            updateShipment();
            showSuccessAlert();

            Platform.runLater(() -> {
                try {
                    Thread.sleep(200);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                navigateToShipment(event);
            });

        } catch (Exception e) {
            System.err.println("Exception during save: " + e.getMessage());
            e.printStackTrace();
            showErrorAlert("Failed to update shipment: " + e.getMessage());
        }
    }

    private boolean validateForm() {
        String destination = destinationField.getText();
        String senderName = senderNameField.getText();
        String senderContact = senderContactField.getText();
        String recipientName = recipientNameField.getText();
        String recipientContact = recipientContactField.getText();
        String type = typeComboBox.getValue();
        String status = statusComboBox.getValue(); // Changed to String

        if (destination == null || destination.trim().isEmpty() ||
                senderName == null || senderName.trim().isEmpty() ||
                senderContact == null || senderContact.trim().isEmpty() ||
                recipientName == null || recipientName.trim().isEmpty() ||
                recipientContact == null || recipientContact.trim().isEmpty() ||
                type == null || type.trim().isEmpty() ||
                status == null || status.trim().isEmpty() ||
                hasVisibleErrors()) {

            showValidationAlert();
            return false;
        }

        return true;
    }

    private boolean hasVisibleErrors() {
        return (errorLabelSendName.isVisible() ||
                errorLabelSendContact.isVisible() ||
                errorLabelRecName.isVisible() ||
                errorLabelRecContact.isVisible());
    }

    private void updateShipment() throws Exception {
        // Handle parcel status changes
        updateParcelStatuses();

        // Update shipment data
        updateShipmentData();

        shipmentRepo.update(currentShipment);
        System.out.println("Shipment updated successfully with ID: " + currentShipment.getID());
    }

    private void updateParcelStatuses() throws Exception {
        Set<Integer> parcelsToRemove = new HashSet<>(originalParcelIds);
        parcelsToRemove.removeAll(selectedParcelIds);

        Set<Integer> parcelsToAdd = new HashSet<>(selectedParcelIds);
        parcelsToAdd.removeAll(originalParcelIds);

        // Reset removed parcels to Unregistered
        for (Integer parcelId : parcelsToRemove) {
            resetParcelStatus(parcelId, ParcelStatus.Unregistered);
        }

        // Set new parcels to Registered
        for (Integer parcelId : parcelsToAdd) {
            resetParcelStatus(parcelId, ParcelStatus.Registered);
        }
    }

    private void updateShipmentData() {
        String destination = destinationField.getText();
        String senderName = senderNameField.getText();
        String senderContact = senderContactField.getText();
        String recipientName = recipientNameField.getText();
        String recipientContact = recipientContactField.getText();
        String type = typeComboBox.getValue();
        String statusString = statusComboBox.getValue();

        // Convert string status back to Status enum
        Status status = Status.fromString(statusString);

        currentShipment.setDestination(destination);
        currentShipment.setSenderName(senderName);
        currentShipment.setSenderTelp(senderContact);
        currentShipment.setReceiverName(recipientName);
        currentShipment.setReceiverTelp(recipientContact);
        currentShipment.setCurrStatus(status);

        // Handle customs info for international shipments
        if ("international".equals(type) && currentShipment instanceof InternationalShipment) {
            InternationalShipment intlShipment = (InternationalShipment) currentShipment;
            String taxCode = taxCodeField.getText() != null ? taxCodeField.getText() : "";
            String documentPath = documentPathField.getText() != null ? documentPathField.getText() : "";
            intlShipment.setCustomsInfo(new CustomsInfo(taxCode, documentPath));
        }

        // Update parcels and date
        List<Integer> parcelIds = new ArrayList<>(selectedParcelIds);
        currentShipment.setParcels(parcelIds);
        currentShipment.setUpdateDate();
    }

    private void showSuccessAlert() {
        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Success");
        successAlert.setHeaderText("Shipment Updated Successfully");
        successAlert.setContentText("Shipment ID: " + currentShipment.getID() +
                "\nDestination: " + currentShipment.getDestination() +
                "\nType: " + typeComboBox.getValue() +
                "\nStatus: " + statusComboBox.getValue() +
                "\nParcels included: " + selectedParcelIds.size());
        successAlert.showAndWait();
    }

    private void showErrorAlert(String message) {
        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
        errorAlert.setTitle("Update Error");
        errorAlert.setHeaderText("Failed to update shipment");
        errorAlert.setContentText(message);
        errorAlert.showAndWait();
    }

    private void showValidationAlert() {
        StringBuilder missingFields = new StringBuilder("Please fill in the following required fields:\n");

        if (destinationField.getText() == null || destinationField.getText().trim().isEmpty()) {
            missingFields.append("- Destination\n");
        }
        if (typeComboBox.getValue() == null || typeComboBox.getValue().trim().isEmpty()) {
            missingFields.append("- Type\n");
        }
        if (statusComboBox.getValue() == null) { // Added status validation
            missingFields.append("- Status\n");
        }
        if (senderNameField.getText() == null || senderNameField.getText().trim().isEmpty()) {
            missingFields.append("- Sender Name\n");
        }
        if (senderContactField.getText() == null || senderContactField.getText().trim().isEmpty()) {
            missingFields.append("- Sender Contact\n");
        }
        if (recipientNameField.getText() == null || recipientNameField.getText().trim().isEmpty()) {
            missingFields.append("- Recipient Name\n");
        }
        if (recipientContactField.getText() == null || recipientContactField.getText().trim().isEmpty()) {
            missingFields.append("- Recipient Contact\n");
        }
//        if (selectedParcelIds.isEmpty()) {
//            missingFields.append("- Select at least one parcel\n");
//        }

        Alert validationAlert = new Alert(Alert.AlertType.WARNING);
        validationAlert.setTitle("Incomplete Information");
        validationAlert.setHeaderText("Missing Required Fields");
        validationAlert.setContentText(missingFields.toString());
        validationAlert.showAndWait();
    }

    // Navigation Methods
    private void navigateToShipment(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/shipment.fxml");
            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            ShipmentController controller = loader.getController();
            if (controller != null) {
                controller.refreshData();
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

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void navigateToPage(MouseEvent event, String pageName) {
        try {
            URL fxmlLocation = getClass().getResource("/fxml/" + pageName);
            if (fxmlLocation == null) {
                showAlert("Navigation Error", "File " + pageName + " not found");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene scene = new Scene(root, width, height);
            currentStage.setScene(scene);
            currentStage.setTitle("Delivora");

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

        } catch (IOException e) {
            showAlert("Navigation Error", "Failed to load page: " + e.getMessage());
        }
    }

    @FXML
    private void handleBackClick(MouseEvent event){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel Confirmation");
        alert.setHeaderText("Are you sure you want to cancel?");
        alert.setContentText("All unsaved changes will be lost.");

        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == yesButton) {
            navigateToPage(event, "shipment.fxml");
        }
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel Confirmation");
        alert.setHeaderText("Are you sure you want to cancel?");
        alert.setContentText("All unsaved changes will be lost.");

        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == yesButton) {
            navigateToPage(event, "parcel.fxml");
        }
    }

    @FXML
    private void handleSettingsClick(MouseEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel Confirmation");
        alert.setHeaderText("Are you sure you want to cancel?");
        alert.setContentText("All unsaved changes will be lost.");

        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == yesButton) {
            navigateToPage(event, "settings.fxml");
        }
    }

    @FXML
    private void handleLogoutClick(MouseEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Confirm Logout");
        alert.setContentText("Are you sure you want to logout?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                auth.logout();
                if (!SessionManager.getInstance().isLoggedIn()){
                    navigateToPage(event, "login.fxml");
                }
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}