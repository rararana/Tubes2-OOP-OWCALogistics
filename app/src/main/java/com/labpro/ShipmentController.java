package com.labpro;

import com.labpro.model.DomesticShipment;
import com.labpro.model.InternationalShipment;
import com.labpro.model.Shipment;
import com.labpro.repository.ShipmentRepository;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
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
import java.util.ArrayList;
import java.util.List;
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
    @FXML private HBox overviewMenuItem;
    @FXML private HBox courierMenuItem;
    @FXML private HBox parcelMenuItem;
    @FXML private HBox profileMenuItem;
    @FXML private HBox settingsMenuItem;
    @FXML private HBox logoutMenuItem;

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
    private int currentPage = 1;
    private final int ITEMS_PER_PAGE = 10;
    private int totalPages = 1;

    // Data - Fixed: Using proper generic type
    private ObservableList<Shipment> shipmentData;
    private List<Shipment> allShipments;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        setupSidebarHoverEffects();
        loadData();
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
        idColumn.setCellValueFactory(new PropertyValueFactory<>("iD"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createDate"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updateDate"));

        // Set up actions column dengan pola yang benar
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

                // SOLUSI: Set action handlers dengan validasi yang lebih baik
                viewBtn.setOnAction(event -> {
                    // Validasi index dan data
                    int rowIndex = getIndex();
                    TableView<Shipment> table = getTableView();

                    if (table != null && table.getItems() != null &&
                            rowIndex >= 0 && rowIndex < table.getItems().size()) {
                        Shipment shipment = table.getItems().get(rowIndex);
                        if (shipment != null) {
                            handleView(shipment);
                        }
                    } else {
                        System.err.println("Invalid row index or null data in view action: " + rowIndex);
                    }
                });

                editBtn.setOnAction(event -> {
                    // Validasi index dan data
                    int rowIndex = getIndex();
                    TableView<Shipment> table = getTableView();

                    if (table != null && table.getItems() != null &&
                            rowIndex >= 0 && rowIndex < table.getItems().size()) {
                        Shipment shipment = table.getItems().get(rowIndex);
                        if (shipment != null) {
                            handleEdit(shipment);
                        }
                    } else {
                        System.err.println("Invalid row index or null data in edit action: " + rowIndex);
                    }
                });

                deleteBtn.setOnAction(event -> {
                    // Validasi index dan data
                    int rowIndex = getIndex();
                    TableView<Shipment> table = getTableView();

                    if (table != null && table.getItems() != null &&
                            rowIndex >= 0 && rowIndex < table.getItems().size()) {
                        Shipment shipment = table.getItems().get(rowIndex);
                        if (shipment != null) {
                            handleDelete(shipment);
                        }
                    } else {
                        System.err.println("Invalid row index or null data in delete action: " + rowIndex);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);
                }
            }
        });

        // Initialize table items
        shipmentTable.setItems(FXCollections.observableArrayList());
    }

    // New method to setup table row click handler
    private void setupTableRowClickHandler() {
        shipmentTable.setRowFactory(tv -> {
            TableRow<Shipment> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    // Double click to navigate to tracking
                    Shipment selectedShipment = row.getItem();
                    navigateToTracking(selectedShipment);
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

    private void addHoverEffect(Button button) {
        addHoverEffectSafe(button, "unknown button");
    }

    private void loadData() {
        try {
            ShipmentRepository shipmentRepo = new ShipmentRepository();

            // SOLUSI: Langsung ambil data dari repository tanpa menambahkan ulang
            ObservableList<com.labpro.model.Shipment> repoShipments = shipmentRepo.findAll();

            // Clear existing data
            allShipments = new ArrayList<>();

            // PERBAIKAN: Tidak perlu membuat repository baru dan addItem
            // Langsung copy data dari repository yang sudah ada
            for (com.labpro.model.Shipment repoShipment : repoShipments) {
                allShipments.add(repoShipment);
            }

            System.out.println("Loaded " + allShipments.size() + " shipments from repository");
            shipmentData = FXCollections.observableArrayList(allShipments);

        } catch (IOException exception) {
            System.err.println("Error loading shipment data: " + exception.getMessage());
            exception.printStackTrace();
            allShipments = new ArrayList<>();
            shipmentData = FXCollections.observableArrayList(); // Initialize empty
        }

        calculateTotalPages();
        updatePaginationControls();
        loadCurrentPageData();
    }

    private void loadCurrentPageData() {
        // SOLUSI UTAMA: Buat ObservableList baru setiap kali load page
        ObservableList<Shipment> pageData = FXCollections.observableArrayList();

        int startIndex = (currentPage - 1) * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, allShipments.size());

        // Add data for current page
        for (int i = startIndex; i < endIndex; i++) {
            if (i < allShipments.size()) { // Extra safety check
                pageData.add(allShipments.get(i));
            }
        }

        System.out.println("Page " + currentPage + ": Showing " + pageData.size() + " items (indices " + startIndex + " to " + (endIndex-1) + ")");

        // PENTING: Clear selection sebelum set items baru
        shipmentTable.getSelectionModel().clearSelection();

        // Set items baru dan refresh table
        shipmentTable.setItems(pageData);
        shipmentTable.refresh(); // Force refresh table display
    }

    // Method tambahan untuk memastikan table di-refresh dengan benar
    private void refreshTable() {
        Platform.runLater(() -> {
            shipmentTable.refresh();
            shipmentTable.getSelectionModel().clearSelection();
        });
    }

    private void calculateTotalPages() {
        // PERBAIKAN: Gunakan allShipments untuk menghitung total pages
        totalPages = (int) Math.ceil((double) allShipments.size() / ITEMS_PER_PAGE);
        if (totalPages == 0) totalPages = 1;
        System.out.println("Total pages: " + totalPages); // Debug log
    }

    private void updatePaginationControls() {
        if (pageLabel != null) {
            pageLabel.setText("Page " + currentPage + " of " + totalPages);
        }
        if (prevBtn != null) {
            prevBtn.setDisable(currentPage <= 1);
        }
        if (nextBtn != null) {
            nextBtn.setDisable(currentPage >= totalPages);
        }
    }

    private void navigateToTracking(Shipment shipment) {
        try {
            System.out.println("Attempting to navigate to tracking page for shipment: " + shipment.getID());

            // Use getClass().getResource() to get the URL
            URL fxmlLocation = getClass().getResource("/fxml/tracking.fxml");

            if (fxmlLocation == null) {
                System.err.println("FXML file not found: /fxml/tracking.fxml");
                // Try alternative paths
                fxmlLocation = getClass().getResource("/tracking.fxml");
                if (fxmlLocation == null) {
                    fxmlLocation = getClass().getResource("tracking.fxml");
                }

                if (fxmlLocation == null) {
                    showError("Navigation Error", "File tracking.fxml tidak ditemukan. Pastikan file ada di folder resources/fxml/");
                    return;
                }
            }

            System.out.println("Found FXML at: " + fxmlLocation.toString());

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            // Get the tracking controller and pass the shipment data
            Object controller = loader.getController();
            if (controller != null) {
                System.out.println("Controller found: " + controller.getClass().getName());
                // Assuming the tracking controller has a method to set shipment data
                try {
                    controller.getClass().getMethod("setShipmentData", Shipment.class).invoke(controller, shipment);
                    System.out.println("Successfully passed shipment data to tracking controller");
                } catch (NoSuchMethodException e) {
                    System.out.println("Warning: setShipmentData method not found in tracking controller");
                } catch (Exception e) {
                    System.out.println("Warning: Could not pass shipment data to tracking controller: " + e.getMessage());
                }
            } else {
                System.out.println("Warning: No controller found for tracking.fxml");
            }

            // Get current stage from the table
            Stage currentStage = (Stage) shipmentTable.getScene().getWindow();

            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene trackingScene = new Scene(root, width, height);
            currentStage.setScene(trackingScene);
            currentStage.setTitle("Delivora - Tracking Detail: " + shipment.getID());

            // Add fade transition
            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to tracking page for shipment: " + shipment.getID());

        } catch (IOException e) {
            System.err.println("IOException during navigation: " + e.getMessage());
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman tracking: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error during navigation: " + e.getMessage());
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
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
            System.out.println("View shipment: " + shipment.getID());
            // Navigate to tracking page when view button is clicked
            navigateToTracking(shipment);
        }
    }

    private void handleEdit(Shipment shipment) {
        if (shipment != null) {
            System.out.println("Edit shipment: " + shipment.getID());
            // Add edit logic here
        }
    }

    private void handleDelete(Shipment shipment) {
        if (shipment != null) {
            System.out.println("Delete shipment: " + shipment.getID());
            // Add confirmation dialog and delete logic here
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Shipment");
            alert.setHeaderText("Are you sure you want to delete this shipment?");
            alert.setContentText("ID: " + shipment.getID() + " - " + shipment.getDestination());

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    shipmentData.remove(shipment);
                    calculateTotalPages();
                    loadCurrentPageData();
                    updatePaginationControls();
                }
            });
        }
    }

    // Pagination handlers
    @FXML
    private void handlePrevious() {
        if (currentPage > 1) {
            currentPage--;
            updatePaginationControls();
            loadCurrentPageData();
            System.out.println("Previous page: " + currentPage);
        }
    }

    @FXML
    private void handleNext() {
        if (currentPage < totalPages) {
            currentPage++;
            updatePaginationControls();
            loadCurrentPageData();
            System.out.println("Next page: " + currentPage);
        }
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
        navigateToPage(event, "overview.fxml");
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void navigateToPage(MouseEvent event, String pageName) {
        try {
            System.out.println("Attempting to navigate to: " + pageName);

            URL fxmlLocation = getClass().getResource("/fxml/" + pageName);
            if (fxmlLocation == null) {
                System.err.println("FXML file not found: /fxml/" + pageName);
                // Try alternative paths
                fxmlLocation = getClass().getResource("/" + pageName);
                if (fxmlLocation == null) {
                    fxmlLocation = getClass().getResource(pageName);
                }

                if (fxmlLocation == null) {
                    showError("Navigation Error", "File " + pageName + " tidak ditemukan");
                    return;
                }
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

            System.out.println("Successfully navigated to " + pageName);

        } catch (IOException e) {
            System.err.println("IOException during navigation to " + pageName + ": " + e.getMessage());
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error during navigation to " + pageName + ": " + e.getMessage());
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        System.out.println("Shipment clicked");
        // Already on shipment page, no navigation needed
    }

    @FXML
    private void handleCourierClick(MouseEvent event) {
        System.out.println("Courier clicked");
        navigateToPage(event, "courier.fxml");
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        System.out.println("Parcel clicked");
        navigateToPage(event, "parcel.fxml");
    }

    @FXML
    private void handleProfileClick(MouseEvent event) {
        System.out.println("Profile clicked");
        navigateToPage(event, "profile.fxml");
    }

    @FXML
    private void handleSettingsClick(MouseEvent event) {
        System.out.println("Settings clicked");
        navigateToPage(event, "settings.fxml");
    }

    @FXML
    private void handleLogoutClick(MouseEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Confirm Logout");
        alert.setContentText("Are you sure you want to logout?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                System.out.println("User logged out");
                navigateToPage(event, "login.fxml");
            }
        });
    }
}