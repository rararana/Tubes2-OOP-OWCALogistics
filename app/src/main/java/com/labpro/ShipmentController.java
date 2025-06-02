package com.labpro;

import javafx.animation.FadeTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class ShipmentController implements Initializable {

    // Sidebar buttons
    @FXML private Button overviewBtn;
    @FXML private Button shipmentBtn;
    @FXML private Button courierBtn;
    @FXML private Button parcelBtn;
    @FXML private Button profileBtn;
    @FXML private Button settingsBtn;
    @FXML private Button logoutBtn;

    // Header elements
    @FXML private Button avatarBtn;

    // Menu Items
    @FXML
    private HBox overviewMenuItem;

    @FXML
    private HBox courierMenuItem;

    @FXML
    private HBox parcelMenuItem;

    @FXML
    private HBox profileMenuItem;

    @FXML
    private HBox settingsMenuItem;

    @FXML
    private HBox logoutMenuItem;

    // Control elements
    @FXML private TextField searchField;
    @FXML private Button allBtn;
    @FXML private Button destinationBtn;
    @FXML private Button sourceBtn;
    @FXML private Button filterBtn;
    @FXML private Button addBtn;

    // Table elements
    @FXML private TableView<Shipment> shipmentTable;
    @FXML private TableColumn<Shipment, String> idColumn;
    @FXML private TableColumn<Shipment, String> destinationColumn;
    @FXML private TableColumn<Shipment, String> typeColumn;
    @FXML private TableColumn<Shipment, String> createdAtColumn;
    @FXML private TableColumn<Shipment, String> updatedAtColumn;
    @FXML private TableColumn<Shipment, Void> actionsColumn;

    // Pagination elements
    @FXML private Label pageLabel;
    @FXML private Button prevBtn;
    @FXML private Button nextBtn;

    // Data
    private ObservableList<Shipment> shipmentData;

    // Model class for shipment data
    public static class Shipment {
        private final SimpleStringProperty id;
        private final SimpleStringProperty destination;
        private final SimpleStringProperty type;
        private final SimpleStringProperty createdAt;
        private final SimpleStringProperty updatedAt;

        public Shipment(String id, String destination, String type, String createdAt, String updatedAt) {
            this.id = new SimpleStringProperty(id);
            this.destination = new SimpleStringProperty(destination);
            this.type = new SimpleStringProperty(type);
            this.createdAt = new SimpleStringProperty(createdAt);
            this.updatedAt = new SimpleStringProperty(updatedAt);
        }

        // Getters
        public String getId() { return id.get(); }
        public String getDestination() { return destination.get(); }
        public String getType() { return type.get(); }
        public String getCreatedAt() { return createdAt.get(); }
        public String getUpdatedAt() { return updatedAt.get(); }

        // Property getters for TableView
        public SimpleStringProperty idProperty() { return id; }
        public SimpleStringProperty destinationProperty() { return destination; }
        public SimpleStringProperty typeProperty() { return type; }
        public SimpleStringProperty createdAtProperty() { return createdAt; }
        public SimpleStringProperty updatedAtProperty() { return updatedAt; }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        setupSidebarHoverEffects();
        loadSampleData();
        setupMenuHoverEffects();
        setupTableRowClickHandler();
    }

    private void setupMenuHoverEffects() {
        // Add hover effects to menu items
        addMenuHoverEffect(overviewMenuItem);
        addMenuHoverEffect(courierMenuItem);
        addMenuHoverEffect(parcelMenuItem);
        addMenuHoverEffect(profileMenuItem);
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

    private void setupTable() {
        // Set up columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        // Set up actions column
        actionsColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
            private final Button viewBtn = new Button("👁");
            private final Button editBtn = new Button("✏️");
            private final Button deleteBtn = new Button("🗑");
            private final HBox buttons = new HBox(5, viewBtn, editBtn, deleteBtn);

            {
                buttons.setAlignment(Pos.CENTER);
                viewBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;");
                editBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;");
                deleteBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;");

                // Add hover effects
                viewBtn.setOnMouseEntered(e -> viewBtn.setStyle("-fx-background-color: #e3f2fd; -fx-border-color: #2196f3; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));
                viewBtn.setOnMouseExited(e -> viewBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));

                editBtn.setOnMouseEntered(e -> editBtn.setStyle("-fx-background-color: #fff3e0; -fx-border-color: #ff9800; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));
                editBtn.setOnMouseExited(e -> editBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));

                deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-background-color: #ffebee; -fx-border-color: #f44336; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));
                deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));

                // Add action handlers
                viewBtn.setOnAction(e -> handleView(getTableRow().getItem()));
                editBtn.setOnAction(e -> handleEdit(getTableRow().getItem()));
                deleteBtn.setOnAction(e -> handleDelete(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
    }

    // New method to setup table row click handler
    private void setupTableRowClickHandler() {
        shipmentTable.setRowFactory(tv -> {
            TableRow<Shipment> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    // Double click to navigate to tracking
                    Shipment selectedShipment = row.getItem();
                    navigateToTracking(event, selectedShipment);
                } else if (event.getClickCount() == 1 && (!row.isEmpty())) {
                    // Single click to select row (optional visual feedback)
                    shipmentTable.getSelectionModel().select(row.getItem());
                }
            });

            // Add hover effect for rows
            row.setOnMouseEntered(e -> {
                if (!row.isEmpty()) {
                    row.setStyle("-fx-background-color: rgba(74, 144, 226, 0.1);");
                }
            });

            row.setOnMouseExited(e -> {
                row.setStyle("");
            });

            return row;
        });
    }

    private void setupSidebarHoverEffects() {
        // Add hover effects to sidebar buttons (except active shipment button)
        // Using correct field names and adding null checks
        addHoverEffectSafe(overviewBtn, "overviewBtn");
        addHoverEffectSafe(courierBtn, "courierBtn");
        addHoverEffectSafe(parcelBtn, "parcelBtn");
        addHoverEffectSafe(profileBtn, "profileBtn");
        addHoverEffectSafe(settingsBtn, "settingsBtn");
        addHoverEffectSafe(logoutBtn, "logoutBtn");
    }

    private void addHoverEffectSafe(Button button, String buttonName) {
        // Add null check to prevent NullPointerException
        if (button == null) {
            System.err.println("Warning: " + buttonName + " is null, skipping hover effect setup");
            return;
        }

        String originalStyle = button.getStyle();
        String hoverStyle = "-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; -fx-background-radius: 8; -fx-alignment: CENTER_LEFT;";

        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(originalStyle));
    }

    // Keep the old method for backward compatibility but make it safe
    private void addHoverEffect(Button button) {
        addHoverEffectSafe(button, "unknown button");
    }

    private void loadSampleData() {
        shipmentData = FXCollections.observableArrayList();

        // Add sample data
        shipmentData.add(new Shipment("SH001", "Jakarta", "Express", "2024-05-29 10:30", "2024-05-30 08:15"));
        shipmentData.add(new Shipment("SH002", "Surabaya", "Regular", "2024-05-29 14:20", "2024-05-30 09:45"));
        shipmentData.add(new Shipment("SH003", "Bandung", "Express", "2024-05-29 16:45", "2024-05-30 11:20"));
        shipmentData.add(new Shipment("SH004", "Medan", "Regular", "2024-05-29 09:15", "2024-05-30 07:30"));
        shipmentData.add(new Shipment("SH005", "Bali", "Express", "2024-05-29 13:30", "2024-05-30 10:10"));
        shipmentData.add(new Shipment("SH006", "Makassar", "Regular", "2024-05-29 11:45", "2024-05-30 12:15"));
        shipmentData.add(new Shipment("SH007", "Yogyakarta", "Express", "2024-05-29 15:20", "2024-05-30 13:45"));

        shipmentTable.setItems(shipmentData);
    }

    // Navigation method to tracking page
    private void navigateToTracking(MouseEvent event, Shipment shipment) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/tracking.fxml");

            if (fxmlLocation == null) {
                showError("Navigation Error", "File tracking.fxml tidak ditemukan di /fxml/tracking.fxml");
                return;
            }

            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            // Get the tracking controller and pass the shipment data
            Object controller = loader.getController();
            if (controller != null) {
                // Assuming the tracking controller has a method to set shipment data
                // You'll need to create this method in your TrackingController
                try {
                    controller.getClass().getMethod("setShipmentData", Shipment.class).invoke(controller, shipment);
                } catch (Exception e) {
                    System.out.println("Warning: Could not pass shipment data to tracking controller: " + e.getMessage());
                    // Continue with navigation even if data passing fails
                }
            }

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene trackingScene = new Scene(root, width, height);
            currentStage.setScene(trackingScene);
            currentStage.setTitle("Delivora - Tracking Detail: " + shipment.getId());

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to tracking page for shipment: " + shipment.getId());

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman tracking: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    // Sidebar action handlers
    @FXML
    private void handleOverview() {
        System.out.println("Overview clicked");
        setActiveButton(overviewBtn);
    }

    @FXML
    private void handleShipment() {
        System.out.println("Shipment clicked");
        setActiveButton(shipmentBtn);
    }

    @FXML
    private void handleCourier() {
        System.out.println("Courier clicked");
        setActiveButton(courierBtn);
    }

    @FXML
    private void handleParcel() {
        System.out.println("Parcel clicked");
        setActiveButton(parcelBtn);
    }

    @FXML
    private void handleProfile() {
        System.out.println("Profile clicked");
    }

    @FXML
    private void handleSettings() {
        System.out.println("Settings clicked");
    }

    @FXML
    private void handleLogout() {
        System.out.println("Logout clicked");
        // Add logout logic here
    }

    // Filter action handlers
    @FXML
    private void handleAllFilter() {
        System.out.println("All filter clicked");
        setActiveFilterButton(allBtn);
    }

    @FXML
    private void handleDestinationFilter() {
        System.out.println("Destination filter clicked");
        setActiveFilterButton(destinationBtn);
    }

    @FXML
    private void handleSourceFilter() {
        System.out.println("Source filter clicked");
        setActiveFilterButton(sourceBtn);
    }

    @FXML
    private void handleFilter() {
        System.out.println("Filter dropdown clicked");
    }

    @FXML
    private void handleAdd() {
        System.out.println("Add clicked");
        // Add new shipment logic here
    }

    // Table action handlers
    private void handleView(Shipment shipment) {
        if (shipment != null) {
            System.out.println("View shipment: " + shipment.getId());
            // Navigate to tracking page when view button is clicked
            MouseEvent dummyEvent = new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, null, 1, false, false, false, false, false, false, false, false, false, false, null);
            navigateToTracking(dummyEvent, shipment);
        }
    }

    private void handleEdit(Shipment shipment) {
        if (shipment != null) {
            System.out.println("Edit shipment: " + shipment.getId());
            // Add edit logic here
        }
    }

    private void handleDelete(Shipment shipment) {
        if (shipment != null) {
            System.out.println("Delete shipment: " + shipment.getId());
            // Add confirmation dialog and delete logic here
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Shipment");
            alert.setHeaderText("Are you sure you want to delete this shipment?");
            alert.setContentText("ID: " + shipment.getId() + " - " + shipment.getDestination());

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    shipmentData.remove(shipment);
                }
            });
        }
    }

    // Pagination handlers
    @FXML
    private void handlePrevious() {
        System.out.println("Previous page clicked");
    }

    @FXML
    private void handleNext() {
        System.out.println("Next page clicked");
    }

    // Helper methods
    private void setActiveButton(Button activeButton) {
        // Reset all sidebar buttons to inactive state
        String inactiveStyle = "-fx-background-color: transparent; -fx-text-fill: #C5CCFF; -fx-background-radius: 8; -fx-alignment: CENTER_LEFT;";
        String activeStyle = "-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-background-radius: 8; -fx-alignment: CENTER_LEFT;";

        // Apply styles with null checks
        if (overviewBtn != null) overviewBtn.setStyle(inactiveStyle);
        if (shipmentBtn != null) shipmentBtn.setStyle(inactiveStyle);
        if (courierBtn != null) courierBtn.setStyle(inactiveStyle);
        if (parcelBtn != null) parcelBtn.setStyle(inactiveStyle);

        // Set active button style
        if (activeButton != null) {
            activeButton.setStyle(activeStyle);
        }

        // Re-setup hover effects for inactive buttons
        setupSidebarHoverEffects();
    }

    private void setActiveFilterButton(Button activeButton) {
        // Reset all filter buttons
        String inactiveStyle = "-fx-background-color: transparent; -fx-text-fill: #666; -fx-background-radius: 8;";
        String activeStyle = "-fx-background-color: #4A90E2; -fx-text-fill: white; -fx-background-radius: 8;";

        if (allBtn != null) {
            allBtn.setStyle(activeButton == allBtn ? activeStyle : inactiveStyle);
        }
        if (destinationBtn != null) {
            destinationBtn.setStyle(activeButton == destinationBtn ? activeStyle : inactiveStyle);
        }
        if (sourceBtn != null) {
            sourceBtn.setStyle(activeButton == sourceBtn ? activeStyle : inactiveStyle);
        }
    }

    @FXML
    private void handleOverviewClick(MouseEvent event) {
        System.out.println("Overview clicked - Navigating back to overview");
        navigateToOverview(event);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void navigateToOverview(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/overview.fxml");

            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene shipmentScene = new Scene(root, width, height);
            currentStage.setScene(shipmentScene);
            currentStage.setTitle("Delivora - Courier Management");

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to courier page");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman courier: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    private void navigateToCourier(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/courier.fxml");

            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene shipmentScene = new Scene(root, width, height);
            currentStage.setScene(shipmentScene);
            currentStage.setTitle("Delivora - Courier Management");

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to courier page");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman courier: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    private void navigateToParcel(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/parcel.fxml");

            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene shipmentScene = new Scene(root, width, height);
            currentStage.setScene(shipmentScene);
            currentStage.setTitle("Delivora - Parcel Management");

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to parcel page");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman parcel: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    private void navigateToProfile(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/profile.fxml");

            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene shipmentScene = new Scene(root, width, height);
            currentStage.setScene(shipmentScene);
            currentStage.setTitle("Delivora - Profile");

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to profile page");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman profile: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        System.out.println("Shipment clicked");
        // Navigate to shipment page
    }

    @FXML
    private void handleCourierClick(MouseEvent event) {
        System.out.println("Courier clicked");
        navigateToCourier(event);
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        System.out.println("Parcel clicked");
        navigateToParcel(event);
    }

    @FXML
    private void handleProfileClick(MouseEvent event) {
        System.out.println("Profile clicked");
        navigateToProfile(event);
    }

    @FXML
    private void handleSettingsClick(MouseEvent event) {
        System.out.println("Settings clicked");
        // Navigate to settings page
    }

    @FXML
    private void handleLogoutClick(MouseEvent event) {
        System.out.println("Logout clicked");
        // Handle logout logic
        // You might want to show a confirmation dialog
    }
}