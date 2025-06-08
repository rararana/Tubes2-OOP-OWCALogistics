package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.labpro.enums.ParcelStatus;
import com.labpro.enums.Status;
import com.labpro.base.InvalidDeleteShipmentException;
import com.labpro.model.Parcel;
import com.labpro.model.SearchCriteria;
import com.labpro.model.Shipment;
import com.labpro.plugin.Plugin;
import com.labpro.plugin.PluginLoader;
import com.labpro.plugin.ReportShipmentPlugin;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.Authentication;
import com.labpro.service.RepositoryManager;
import com.labpro.service.SessionManager;
import com.labpro.service.ShipmentManager;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class ShipmentController implements Initializable {

    // Header elements
    @FXML private Button avatarBtn;
    @FXML private HBox menuShipment;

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
    @FXML private ComboBox<Status> statusComboBox;
    @FXML private Button clearBtn;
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
    @FXML AdminSidebarController sidebarController;

    private Authentication auth = new Authentication();
    private int currentPage = 1;
    private final int ITEMS_PER_PAGE = 10;
    private int totalPages = 1;

    // Data
    private ObservableList<Shipment> shipmentData;
    private List<Shipment> allShipments;
    private List<Shipment> filteredShipments;
    private ShipmentRepository shipmentRepo;
    private ParcelRepository parcelRepo;
    private ShipmentManager shipmentManager;

    // Search and filter state
    private String currentSearchTerm = "";
    private String currentFilterType = "All";
    private Status currentFilterStatus = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();
        parcelRepo = RepositoryManager.getInstance().getParcelRepository();
        shipmentManager = new ShipmentManager();

        setupTable();
        setupSidebarHoverEffects();
        loadData();
        setupMenuHoverEffects();
        setupTableRowClickHandler();
        setupSearchFunctionality();
        setupStatusComboBox();
        loadPluginWidget();

        if (sidebarController != null) {
            sidebarController.setActiveMenu(AdminSidebarController.ActivePage.SHIPMENT);
        }
    }

    private void loadPluginWidget() {
        System.out.println("DEBUG MASUK LOAD PLUGIN WIDGET SHIPMENT");
        for (Plugin plugin : PluginLoader.getAllPlugins()) {
            if (plugin instanceof ReportShipmentPlugin) {
                System.out.println("ADA PLUGIN SHIPMENT");
                Node widget = plugin.getWidget();
                ReportShipmentPlugin shipmentPlugin = (ReportShipmentPlugin) plugin;

                // Replace placeholder label with the plugin's widget
                menuShipment.getChildren().add(widget);
                shipmentPlugin.setDataSupplier(() -> {
                    return (filteredShipments != null) ? filteredShipments : allShipments;
                });
                return;
            }
        }
    }

    // Setup status combo box with all available statuses
    private void setupStatusComboBox() {
        ObservableList<Status> statusOptions = FXCollections.observableArrayList();
        statusOptions.add(null); // Add null option for "All statuses"
        statusOptions.addAll(Status.values());

        statusComboBox.setItems(statusOptions);
        statusComboBox.setPromptText("All statuses");

        // Custom cell factory to display "All statuses" for null value
        statusComboBox.setButtonCell(new javafx.scene.control.ListCell<Status>() {
            @Override
            protected void updateItem(Status item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("All statuses");
                } else {
                    setText(item.getString()); // Use the Indonesian status text
                }
            }
        });

        statusComboBox.setCellFactory(listView -> new javafx.scene.control.ListCell<Status>() {
            @Override
            protected void updateItem(Status item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("All statuses");
                } else {
                    setText(item.getString()); // Use the Indonesian status text
                }
            }
        });

        // Add listener for status selection
        statusComboBox.setOnAction(event -> {
            currentFilterStatus = statusComboBox.getValue();
            performSearch();
        });
    }

    // Setup search functionality
    private void setupSearchFunctionality() {
        // Add listener to search field for real-time search
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            currentSearchTerm = newValue.trim();
            performSearch();
        });

        // Set initial filter button state
        setActiveFilterButton(allBtn);
    }

    // Perform comprehensive search
    private void performSearch() {
        if (allShipments == null || allShipments.isEmpty()) {
            return;
        }

        try {
            if (isEmptySearch()) {
                // No search criteria - show all shipments
                filteredShipments = new ArrayList<>(allShipments);
            } else {
                // Create search criteria using the constructor
                SearchCriteria criteria = new SearchCriteria(
                        currentSearchTerm.isEmpty() ? null : currentSearchTerm,  // keyword
                        currentFilterType,                                       // type
                        currentFilterStatus,                                     // status
                        null                                                     // taxCode (could be added later)
                );

                // Use ShipmentManager to perform search
                filteredShipments = shipmentManager.searchShipments(criteria);
            }

            // Reset to first page and update display
            currentPage = 1;
            calculateTotalPages();
            updatePaginationControls();
            loadCurrentPageData();

            System.out.println("Search completed: found " + filteredShipments.size() + " results");
            System.out.println("  - Keyword: '" + currentSearchTerm + "'");
            System.out.println("  - Type: '" + currentFilterType + "'");
            System.out.println("  - Status: " + (currentFilterStatus != null ? currentFilterStatus.getString() : "All"));

        } catch (IOException e) {
            System.err.println("Error performing search: " + e.getMessage());
            showError("Search Error", "Failed to perform search: " + e.getMessage());
        }
    }

    private boolean isEmptySearch() {
        return currentSearchTerm.isEmpty() &&
                currentFilterType.equals("All") &&
                currentFilterStatus == null;
    }

    // Clear all search filters
    @FXML
    private void handleClearFilters() {
        searchField.clear();
        currentSearchTerm = "";
        currentFilterType = "All";
        currentFilterStatus = null;

        setActiveFilterButton(allBtn);
        statusComboBox.setValue(null);
        performSearch();

        System.out.println("All filters cleared");
    }

    private void setupMenuHoverEffects() {
        addMenuHoverEffect(overviewMenuItem);
        addMenuHoverEffect(courierMenuItem);
        addMenuHoverEffect(parcelMenuItem);
        addMenuHoverEffect(settingsMenuItem);
        addMenuHoverEffect(logoutMenuItem);
    }

    public void refreshData() {
        loadData();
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
        idColumn.setCellValueFactory(new PropertyValueFactory<>("iD"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createDate"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updateDate"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

        createdAtColumn.setCellValueFactory(cellData -> {
            LocalDateTime createDate = cellData.getValue().getCreateDate();
            String formatted = (createDate != null) ? formatter.format(createDate) : "";
            return new ReadOnlyStringWrapper(formatted);
        });

        updatedAtColumn.setCellValueFactory(cellData -> {
            LocalDateTime updateDate = cellData.getValue().getUpdateDate();
            String formatted = (updateDate != null) ? formatter.format(updateDate) : "";
            return new ReadOnlyStringWrapper(formatted);
        });


        actionsColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
            private final Button viewBtn = new Button();
            private final Button editBtn = new Button();
            private final Button deleteBtn = new Button();
            private final HBox buttons = new HBox(5, viewBtn, editBtn, deleteBtn);

            {
                buttons.setAlignment(Pos.CENTER);
                try {
                    Image viewIcon = new Image(getClass().getResourceAsStream("/icon/EyeIcon.png"));
                    ImageView viewIconView = new ImageView(viewIcon);
                    viewIconView.setFitWidth(20);
                    viewIconView.setFitHeight(20);
                    viewIconView.setPreserveRatio(true);
                    viewBtn.setGraphic(viewIconView);
                } catch (Exception e) {
                    System.err.println("Error loading EyeIcon.png: " + e.getMessage());
                    viewBtn.setText("👁");
                }

                // Untuk Edit Button
                try {
                    Image editIcon = new Image(getClass().getResourceAsStream("/icon/EditIcon.png"));
                    ImageView editIconView = new ImageView(editIcon);
                    editIconView.setFitWidth(20);
                    editIconView.setFitHeight(20);
                    editIconView.setPreserveRatio(true);
                    editBtn.setGraphic(editIconView);
                } catch (Exception e) {
                    System.err.println("Error loading EditIcon.png: " + e.getMessage());
                    editBtn.setText("✏️");
                }

                // Untuk Delete Button
                try {
                    Image deleteIcon = new Image(getClass().getResourceAsStream("/icon/DeleteIcon.png"));
                    ImageView deleteIconView = new ImageView(deleteIcon);
                    deleteIconView.setFitWidth(20);
                    deleteIconView.setFitHeight(20);
                    deleteIconView.setPreserveRatio(true);
                    deleteBtn.setGraphic(deleteIconView);
                } catch (Exception e) {
                    System.err.println("Error loading DeleteIcon.png: " + e.getMessage());
                    deleteBtn.setText("🗑"); // Fallback
                }

                viewBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;");
                editBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;");
                deleteBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;");

                viewBtn.setOnMouseEntered(e -> viewBtn.setStyle("-fx-background-color: #e3f2fd; -fx-border-color: #2196f3; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));
                viewBtn.setOnMouseExited(e -> viewBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));

                editBtn.setOnMouseEntered(e -> editBtn.setStyle("-fx-background-color: #fff3e0; -fx-border-color: #ff9800; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));
                editBtn.setOnMouseExited(e -> editBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));

                deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-background-color: #ffebee; -fx-border-color: #f44336; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));
                deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #ddd; -fx-border-radius: 4; -fx-min-width: 30; -fx-min-height: 25;"));

                viewBtn.setOnAction(event -> {
                    int rowIndex = getIndex();
                    TableView<Shipment> table = getTableView();

                    if (table != null && table.getItems() != null &&
                            rowIndex >= 0 && rowIndex < table.getItems().size()) {
                        Shipment shipment = table.getItems().get(rowIndex);
                        if (shipment != null) {
                            handleView(shipment);
                        }
                    }
                });

                editBtn.setOnMouseClicked(event -> {
                    Shipment shipment = getTableView().getItems().get(getIndex());
                    try {
                        handleEdit(event, shipment);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });

                deleteBtn.setOnAction(event -> {
                    int rowIndex = getIndex();
                    TableView<Shipment> table = getTableView();

                    if (table != null && table.getItems() != null &&
                            rowIndex >= 0 && rowIndex < table.getItems().size()) {
                        Shipment shipment = table.getItems().get(rowIndex);
                        if (shipment != null) {
                            handleDelete(shipment);
                        }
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

        shipmentTable.setItems(FXCollections.observableArrayList());
    }

    private void setupTableRowClickHandler() {
        shipmentTable.setRowFactory(tv -> {
            TableRow<Shipment> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Shipment selectedShipment = row.getItem();
                    navigateToTracking(selectedShipment);
                } else if (event.getClickCount() == 1 && (!row.isEmpty())) {
                    shipmentTable.getSelectionModel().select(row.getItem());
                }
            });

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
        // Add any sidebar hover effects if needed
    }

    private void loadData() {
        try {

            ObservableList<com.labpro.model.Shipment> repoShipments = shipmentRepo.findAll();
            allShipments = new ArrayList<>();

            for (com.labpro.model.Shipment repoShipment : repoShipments) {
                allShipments.add(repoShipment);
            }

            System.out.println("Loaded " + allShipments.size() + " shipments from repository");

            // Initialize filtered shipments with all shipments
            filteredShipments = new ArrayList<>(allShipments);
            shipmentData = FXCollections.observableArrayList(allShipments);

        } catch (IOException exception) {
            System.err.println("Error loading shipment data: " + exception.getMessage());
            exception.printStackTrace();
            allShipments = new ArrayList<>();
            filteredShipments = new ArrayList<>();
            shipmentData = FXCollections.observableArrayList();
        }

        calculateTotalPages();
        updatePaginationControls();
        loadCurrentPageData();
    }

    private void loadCurrentPageData() {
        ObservableList<Shipment> pageData = FXCollections.observableArrayList();

        // Use filtered shipments instead of all shipments
        List<Shipment> sourceList = (filteredShipments != null) ? filteredShipments : allShipments;

        int startIndex = (currentPage - 1) * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, sourceList.size());

        for (int i = startIndex; i < endIndex; i++) {
            if (i < sourceList.size()) {
                pageData.add(sourceList.get(i));
            }
        }

        System.out.println("Page " + currentPage + ": Showing " + pageData.size() + " items (indices " + startIndex + " to " + (endIndex-1) + ")");

        shipmentTable.getSelectionModel().clearSelection();
        shipmentTable.setItems(pageData);
        shipmentTable.refresh();
    }

    public void refreshTable() {
        Platform.runLater(() -> {
            shipmentTable.refresh();
            shipmentTable.getSelectionModel().clearSelection();
        });
    }

    private void calculateTotalPages() {
        // Use filtered shipments for pagination calculation
        List<Shipment> sourceList = (filteredShipments != null) ? filteredShipments : allShipments;
        totalPages = (int) Math.ceil((double) sourceList.size() / ITEMS_PER_PAGE);
        if (totalPages == 0) totalPages = 1;
        System.out.println("Total pages: " + totalPages);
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

    // Filter action handlers
    @FXML
    private void handleAllFilter() {
        System.out.println("All filter clicked");
        currentFilterType = "All";
        setActiveFilterButton(allBtn);
        performSearch();
    }

    @FXML
    private void handleDestinationFilter() {
        System.out.println("Domestic filter clicked");
        currentFilterType = "Domestic";
        setActiveFilterButton(destinationBtn);
        performSearch();
    }

    @FXML
    private void handleSourceFilter() {
        System.out.println("International filter clicked");
        currentFilterType = "International";
        setActiveFilterButton(sourceBtn);
        performSearch();
    }

    @FXML
    private void handleAdd(MouseEvent event) {
        System.out.println("Add clicked");
        navigateToPage(event, "addshipment.fxml");
    }

    // Table action handlers
    private void handleView(Shipment shipment) {
        if (shipment != null) {
            System.out.println("View shipment: " + shipment.getID());
            showParcelDetailPopup(shipment);
        }
    }

    // Tambahkan method ini untuk menampilkan popup FXML
    private void showParcelDetailPopup(Shipment shipment) {
        try {
            // Load FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/parcelpopup.fxml"));
            Parent root = loader.load();

            // Get controller and set data
            ParcelPopupController controller = loader.getController();
            controller.setShipmentData(shipment);

            // Create new stage for popup
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Parcel Detail - Shipment " + shipment.getID());
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(shipmentTable.getScene().getWindow());
            dialogStage.initStyle(StageStyle.DECORATED);

            // Set scene
            Scene scene = new Scene(root);
            dialogStage.setScene(scene);

            // Configure stage
            dialogStage.setResizable(true);
            dialogStage.setMinWidth(500);
            dialogStage.setMinHeight(400);

            // Show and wait
            dialogStage.showAndWait();

        } catch (IOException e) {
            System.err.println("Error showing parcel detail popup: " + e.getMessage());
            e.printStackTrace();
            showError("Popup Error", "Failed to show parcel details: " + e.getMessage());
        }
    }

    private void navigateToPage(MouseEvent event, Parent root) {
        try {
            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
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

            System.out.println("Successfully navigated to page");

        } catch (Exception e) {
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }



    private void handleEdit(MouseEvent event, Shipment shipment) throws IOException {
        if (shipment != null) {
            System.out.println("Edit shipment: " + shipment.getID());

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/editshipment.fxml"));
            Parent root = loader.load();
            EditShipmentController controller = loader.getController();

            controller.setEditedShipment(shipment);

            navigateToPage(event, root);
        }
    }


    private void handleDelete(Shipment shipment) {
        System.out.println("Delete parcel: " + shipment.getID());
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Parcel");
        alert.setHeaderText("Delete Parcel Confirmation");
        alert.setContentText("Are you sure you want to delete parcel " + shipment.getID() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
//                ParcelRepository parcelRepo = new ParcelRepository();
                try {
                    if(shipment.getCurrStatus() == Status.Sent) throw new InvalidDeleteShipmentException();

                    List<Integer> parcelList = shipment.getParcels();
                    for (Integer parcelId: parcelList) {
                        Parcel currParcel = parcelRepo.findByID(parcelId);
                        currParcel.setStatus(ParcelStatus.Unregistered);
                    }
                    shipmentRepo.delete(shipment.getID());
                } catch (IOException e) {
                    showError("Delete Shipment Exception", "Error deleting shipment");
                } catch (InvalidDeleteShipmentException e) {
                    showError("Delete Shipment Failed", e.getMessage());
                }
                calculateTotalPages();

                // Adjust current page if necessary
                if (currentPage > totalPages && totalPages > 0) {
                    currentPage = totalPages;
                }

                updatePaginationControls();
                //loadCurrentPageData();
                System.out.println("Shipment deleted: " + shipment.getID());
                loadData();
            }
        });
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

    private void setActiveFilterButton(Button activeButton) {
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

    private void navigateToTracking(Shipment shipment) {
        try {
            System.out.println("Attempting to navigate to tracking page for shipment: " + shipment.getID());

            URL fxmlLocation = getClass().getResource("/fxml/tracking.fxml");

            if (fxmlLocation == null) {
                System.err.println("FXML file not found: /fxml/tracking.fxml");
                showError("Navigation Error", "File tracking.fxml not found");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            TrackingController controller = loader.getController();
            if (controller != null) {
                controller.setShipmentData(shipment);
            }

            Stage currentStage = (Stage) shipmentTable.getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene trackingScene = new Scene(root, width, height);
            currentStage.setScene(trackingScene);
            currentStage.setTitle("Delivora - Tracking Detail: " + shipment.getID());

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

        } catch (IOException e) {
            System.err.println("IOException during navigation: " + e.getMessage());
            e.printStackTrace();
            showError("Navigation Error", "Failed to load tracking page: " + e.getMessage());
        }
    }

    @FXML
    private void handleOverviewClick(MouseEvent event) {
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
            URL fxmlLocation = getClass().getResource("/fxml/" + pageName);
            if (fxmlLocation == null) {
                showError("Navigation Error", "File " + pageName + " not found");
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
            showError("Navigation Error", "Failed to load page: " + e.getMessage());
        }
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        System.out.println("Shipment clicked");
    }

    @FXML
    private void handleCourierClick(MouseEvent event) {
        navigateToPage(event, "courier.fxml");
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        navigateToPage(event, "parcel.fxml");
    }

    @FXML
    private void handleSettingsClick(MouseEvent event) {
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
                auth.logout();
                if (!SessionManager.getInstance().isLoggedIn()){
                    navigateToPage(event, "login.fxml");
                }
            }
        });
    }
}