package com.labpro.controller;

import com.labpro.enums.ParcelStatus;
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

public class AddShipmentController implements Initializable {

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

    private Authentication auth = new Authentication();
    private Set<Integer> selectedParcelIds = new HashSet<>();
    private boolean isUpdatingSelection = false;
    private List<Courier> allCouriers = new ArrayList<>();

    // Pagination - Fixed field names to match FXML
    @FXML private Label parcelPageLabel;
    @FXML private Button parcelPrevBtn;
    @FXML private Button parcelNextBtn;

    // Action Buttons
    @FXML private Button cancelBtn;
    @FXML private Button saveBtn;
    @FXML private Button avatarBtn;
    @FXML private AdminSidebarController sidebarController;

    // Data and Pagination
    private ObservableList<Parcel> parcelData;
    private List<Parcel> allParcels;
    private int currentPage = 1;
    private final int itemsPerPage = 5;
    private int totalPages = 1;
    ParcelRepository parcelRepo = RepositoryManager.getInstance().getParcelRepository();
    ShipmentRepository shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();
    CourierRepository courierRepo = RepositoryManager.getInstance().getCourierRepository();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        selectedParcelIds = new HashSet<>();
        initializeErrorLabels();
        setupTable();
        setupTypeComboBox();
        setupCourierComboBox();
        loadData();
        loadCourierData();
        updatePagination();
        loadCurrentPageData();
        setupMenuHoverEffects();
        setupTextField();
        if (sidebarController != null) {
            sidebarController.setActiveMenu(AdminSidebarController.ActivePage.SHIPMENT);
        }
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
            if (!newVal.trim().matches("\\d+")) {
                showError("Sender contact must contain only digits (0-9)", "Sender Contact");
            } else if (newVal.trim().length() < 10 || newVal.trim().length() > 15) {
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
            if (!newVal.trim().matches("\\d+")) {
                showError("Recipient contact must contain only digits (0-9)", "Recipient Contact");
            } else if (newVal.trim().length() < 10 || newVal.trim().length() > 15) {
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
            final Label finalErrorLabel = errorLabel; // Make it effectively final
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
        courierComboBox.setValue(null); // Clear courier selection
        taxCodeField.clear();
        documentPathField.clear();

        // Clear all selections
        selectedParcelIds.clear();

        // Reset to first page
        currentPage = 1;
        updatePagination();
        loadCurrentPageData();
    }

    private void loadData() {
        try {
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
        System.out.println("Save clicked - Starting save process");

        // Validate form fields
        String destination = destinationField.getText();
        String senderName = senderNameField.getText();
        String senderContact = senderContactField.getText();
        String recipientName = recipientNameField.getText();
        String recipientContact = recipientContactField.getText();
        String type = typeComboBox.getValue();
        String selectedCourier = courierComboBox.getValue();

        // Check if all required fields are filled (courier is now optional)
        if (destination != null && !destination.trim().isEmpty() &&
                senderName != null && !senderName.trim().isEmpty() &&
                senderContact != null && !senderContact.trim().isEmpty() &&
                recipientName != null && !recipientName.trim().isEmpty() &&
                recipientContact != null && !recipientContact.trim().isEmpty() &&
                type != null && !type.trim().isEmpty() &&
                !selectedParcelIds.isEmpty() && !hasVisibleErrors()) {

            try {
                System.out.println("Creating shipment with:");
                System.out.println("- Destination: " + destination);
                System.out.println("- Type: " + type);
                System.out.println("- Sender: " + senderName + " (" + senderContact + ")");
                System.out.println("- Recipient: " + recipientName + " (" + recipientContact + ")");
                System.out.println("- Courier: " + (selectedCourier != null ? selectedCourier : "Not assigned"));
                System.out.println("- Selected parcels: " + selectedParcelIds.size());

                // Get courier ID (can be 0 if not assigned)
                int courierId = 0;
                if (selectedCourier != null && !selectedCourier.trim().isEmpty()) {
                    courierId = getSelectedCourierId();
                }
                System.out.println("- Courier ID: " + courierId);

                // Create shipment based on type
                Shipment newShipment;

                if("international".equals(type)){
                    // For international shipments, get customs info
                    String taxCode = taxCodeField.getText() != null ? taxCodeField.getText() : "";
                    String documentPath = documentPathField.getText() != null ? documentPathField.getText() : "";

                    newShipment = new InternationalShipment(destination, senderName, senderContact,
                            recipientName, recipientContact,
                            new CustomsInfo(taxCode, documentPath));

                    System.out.println("Created InternationalShipment with customs info");
                } else {
                    newShipment = new DomesticShipment(destination, senderName, senderContact,
                            recipientName, recipientContact);

                    System.out.println("Created DomesticShipment");
                }

                // Set parcels and update date
                List<Integer> parcelIds = new ArrayList<>(selectedParcelIds);
                newShipment.setParcels(parcelIds);
                newShipment.setUpdateDate();

                // Assign courier only if selected
                if (courierId > 0) {
                    newShipment.updateIDCourier(courierId);
                    System.out.println("Assigned courier ID: " + courierId + " to shipment");
                } else {
                    System.out.println("No courier assigned - shipment will remain in WaitingConfirm status");
                }

                System.out.println("Current Status: " + newShipment.getCurrStatus());

                // Save shipment to repository
                shipmentRepo.addItem(newShipment);
                System.out.println("Shipment saved successfully with ID: " + newShipment.getID());

                // Update parcel status to Registered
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
                String courierInfo = courierId > 0 ? "\nCourier: " + selectedCourier : "\nCourier: Not assigned (WaitingConfirm)";
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Success");
                successAlert.setHeaderText("Shipment Created Successfully");
                successAlert.setContentText("Shipment ID: " + newShipment.getID() +
                        "\nDestination: " + destination +
                        "\nType: " + type +
                        "\nStatus: " + newShipment.getCurrStatus() +
                        courierInfo +
                        "\nParcels included: " + selectedParcelIds.size() +
                        "\nParcels updated: " + successfulUpdates);
                successAlert.showAndWait();

                // Clear form and reload data
                clearForm();
                loadData();

                // Navigate to shipment page
                Platform.runLater(() -> {
                    try {
                        Thread.sleep(200); // Wait for file to be saved
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                    navigateToPage(event, "shipment.fxml");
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
            // Show validation error (courier is no longer required)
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

    private int getSelectedCourierId() {
        String selectedValue = courierComboBox.getValue();
        if (selectedValue == null || selectedValue.trim().isEmpty()) {
            return 0; // No courier selected
        }

        // Try to extract ID from format "Name (ID: xxx)"
        if (selectedValue.contains("(ID: ") && selectedValue.contains(")")) {
            try {
                int startIndex = selectedValue.indexOf("(ID: ") + 5;
                int endIndex = selectedValue.indexOf(")", startIndex);
                String idStr = selectedValue.substring(startIndex, endIndex);
                return Integer.parseInt(idStr);
            } catch (Exception e) {
                System.err.println("Error parsing courier ID from: " + selectedValue);
            }
        }

        String searchName = selectedValue.toLowerCase().trim();
        for (Courier courier : allCouriers) {
            if (courier.getCourierName().toLowerCase().contains(searchName)) {
                return courier.getID();
            }
        }

        return 0;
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

    private boolean hasVisibleErrors() {
        return (errorLabelSendName.isVisible() ||
                errorLabelSendContact.isVisible() ||
                errorLabelRecName.isVisible() ||
                errorLabelRecContact.isVisible());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}