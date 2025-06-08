package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Consumer;

import com.labpro.enums.Status;
import com.labpro.model.Courier;
import com.labpro.model.Shipment;
import com.labpro.service.Authentication;
import com.labpro.service.Notification;
import com.labpro.service.SessionManager;
import com.labpro.service.ShipmentManager;

import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class DashboardController implements Initializable {

    @FXML private TableView<ShipmentSummary> deliveryTable;
    @FXML private TableColumn<ShipmentSummary, String> idsColumn;
    @FXML private TableColumn<ShipmentSummary, String> receiverNameColumn;
    @FXML private TableColumn<ShipmentSummary, String> destinationColumn;
    @FXML private TableColumn<ShipmentSummary, String> statusColumn;
    @FXML private TableColumn<ShipmentSummary, Void> actionsColumn;

    @FXML private Label pageLabel;
    @FXML private Label usernameField;
    @FXML private Button prevBtn;
    @FXML private Button nextBtn;
    @FXML private Button avatarBtn;
    @FXML private ImageView userAvatarView;

    // Navigation menu items
    @FXML private HBox dashboardMenuItem;
    @FXML private HBox profileMenuItem;
    @FXML private HBox logoutMenuItem;

    @FXML private Button notificationBtn;
    @FXML private Label notificationBadge;

    @FXML private CourierSidebarController sidebarController;

    private final Authentication auth;
    private final ShipmentManager shipmentMgr;
    private ObservableList<ShipmentSummary> ShipmentList;

    private CourierDashboard dashboard;
    private int currentPage = 1;
    private final int itemsPerPage;
    private int totalPages = 1;

    private Courier currentCourier;

    // Notification service
    private Notification notification;
    private LocalDateTime loginTime;

    public DashboardController() {
        this.auth = new Authentication();
        this.shipmentMgr = new ShipmentManager();
        this.itemsPerPage = 8;
        this.notification = Notification.getInstance();
        this.loginTime = LocalDateTime.now();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Pastikan pengguna sudah login sebelum DashboardController dimuat.
        if (SessionManager.getInstance().isLoggedIn() && SessionManager.getInstance().getCurrentUser().getCourier() != null) {
            currentCourier = SessionManager.getInstance().getCurrentUser().getCourier();
            dashboard = new CourierDashboard(currentCourier.getID());
        } else {
            System.err.println("Error: Courier not logged in for DashboardController. Redirecting to login.");
            return;
        }

        setupTableColumns();
        loadShipmentSummary();
        setupPagination();
        updatePageLabel();
        setupMenuHoverEffects();
        setUsernameField();
        setupProfileImage();
        setupNotification();

        if (sidebarController != null) {
            sidebarController.setActiveMenu(CourierSidebarController.ActivePage.DASHBOARD);
        }
    }

    private void setupProfileImage() {
        if (currentCourier != null && currentCourier.getPhoto() != null && !currentCourier.getPhoto().isEmpty()) {
            System.out.println("Loading photo from: " + currentCourier.getPhoto());
            try {
                Image image = new Image("file:" + currentCourier.getPhoto());

                if (userAvatarView != null) {
                    userAvatarView.setImage(image);
                }

                System.out.println("Profile image loaded successfully");
            } catch (Exception e) {
                System.out.println("Error loading image: " + e.getMessage());
                setDefaultProfileImage();
            }
        } else {
            setDefaultProfileImage();
        }
    }

    private void setupNotification() {
        // Initialize notification button if it exists in FXML
        if (notificationBtn != null) {
            notificationBtn.setOnAction(e -> handleNotificationClick());

            // Initially hide notification badge
            if (notificationBadge != null) {
                notificationBadge.setVisible(false);
            }
        }

        // Start notification service for current courier
        Notification.startNotification(
                currentCourier,
                loginTime,
                this::handleNewShipmentsNotification
        );

        System.out.println("Notification service initialized for courier: " + currentCourier.getCourierName());
    }

    /**
     * Handle new shipments notification callback
     */
    private void handleNewShipmentsNotification(java.util.List<Shipment> newShipments) {
        if (newShipments == null || newShipments.isEmpty()) return;

        System.out.println("New shipments detected: " + newShipments.size());

        // Show notification badge if button exists
        if (notificationBadge != null) {
            notificationBadge.setText(String.valueOf(newShipments.size()));
            notificationBadge.setVisible(true);

            // Add pulsing animation to notification badge
            ScaleTransition pulse = new ScaleTransition(Duration.millis(500), notificationBadge);
            pulse.setFromX(1.0);
            pulse.setFromY(1.0);
            pulse.setToX(1.2);
            pulse.setToY(1.2);
            pulse.setCycleCount(javafx.animation.Animation.INDEFINITE);
            pulse.setAutoReverse(true);
            pulse.play();
        }

        // Show popup notification
        Stage currentStage = (Stage) avatarBtn.getScene().getWindow();
        NotificationPopup.showNewShipmentsNotification(newShipments, currentStage);

        // Also show a simple toast for quick info
        String message = "🔔 " + newShipments.size() + " new shipment(s) assigned!";
        NotificationPopup.showToastNotification(message, currentStage);

        // Refresh the table to show new data
        loadShipmentSummary();
    }

    /**
     * Handle notification button click
     */
    private void handleNotificationClick() {
        // Hide notification badge
        if (notificationBadge != null) {
            notificationBadge.setVisible(false);
        }

        // Force check for new notifications
        Notification.checkNow();

        // Or you could show a notification history dialog here
        showNotificationHistory();
    }

    /**
     * Show notification history or settings
     */
    private void showNotificationHistory() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notifications");
        alert.setHeaderText("Notification Center");
        alert.setContentText("You are now up to date with all notifications.\n\n" +
                "The system automatically checks for new shipments assigned to you " +
                "and will notify you when new ones arrive.");

        // Style the dialog
        alert.getDialogPane().setStyle("-fx-font-family: 'System'; -fx-font-size: 14px;");

        alert.showAndWait();
    }

    private void setDefaultProfileImage() {
        if (userAvatarView != null) {
            userAvatarView.setImage(null);
        }
    }

    private void setUsernameField(){
        if (currentCourier != null) {
            usernameField.setText(currentCourier.getCourierName());
        } else {
            usernameField.setText("Guest");
        }
    }

    private void setupMenuHoverEffects() {
        addMenuHoverEffect(profileMenuItem);
        addMenuHoverEffect(logoutMenuItem);
        if (dashboardMenuItem != null) {
            addMenuHoverEffect(dashboardMenuItem);
        }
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

    private void setupTableColumns() {
        idsColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        receiverNameColumn.setCellValueFactory(new PropertyValueFactory<>("receiverName"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("statusText"));

        // Setup actions column with Edit/Save/Cancel buttons
        actionsColumn.setCellFactory(param -> new TableCell<ShipmentSummary, Void>() {
            private final Button editBtn = new Button("EDIT");
            private final Button saveBtn = new Button("SAVE");
            private final Button cancelBtn = new Button("CANCEL");
            private final HBox actionBox = new HBox(10);
            private Status originalStatus;

            {
                // Style buttons
                editBtn.setStyle("-fx-background-color: #4A90E2; -fx-text-fill: white; -fx-background-radius: 4; -fx-font-size: 11px; -fx-padding: 5 15;");
                saveBtn.setStyle("-fx-background-color: #5CB85C; -fx-text-fill: white; -fx-background-radius: 4; -fx-font-size: 11px; -fx-padding: 5 15;");
                cancelBtn.setStyle("-fx-background-color: #D9534F; -fx-text-fill: white; -fx-background-radius: 4; -fx-font-size: 11px; -fx-padding: 5 15;");

                actionBox.setAlignment(Pos.CENTER);
                actionBox.setPadding(new Insets(5));

                // Edit button action
                editBtn.setOnAction(e -> {
                    if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                        ShipmentSummary data = getTableView().getItems().get(getIndex());
                        originalStatus = data.getStatus();
                        System.out.println("Storing original status: " + originalStatus);

                        data.setEditing(true);
                        updateActionButtons();
                        getTableView().refresh();
                    }
                });

                // Save button action
                saveBtn.setOnAction(e -> {
                    try {
                        if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                            ShipmentSummary data = getTableView().getItems().get(getIndex());
                            Status newStatus = null;

                            if (getGraphic() instanceof ComboBox) {
                                ComboBox<Status> combo = (ComboBox<Status>) getGraphic();
                                newStatus = combo.getValue();
                            } else {
                                newStatus = data.getStatus();
                            }

                            System.out.println("Attempting to save status: " + originalStatus + " -> " + newStatus);

                            Shipment editedShipment = shipmentMgr.getShipmentByID(data.getId());

                            if (editedShipment != null && editedShipment.canUpdateStatus(newStatus)) {
                                editedShipment.setCurrStatus(newStatus);
                                editedShipment.updateCurrStatus();

                                boolean updateSuccess = shipmentMgr.updateShipment(editedShipment);

                                if (updateSuccess) {
                                    data.setStatus(newStatus);
                                    data.setEditing(false);
                                    updateActionButtons();
                                    showInfo("Update Success", "Shipment status updated successfully.");
                                } else {
                                    showError("Update Failed", "Failed to update shipment in database.");
                                    if (originalStatus != null) {
                                        data.setStatus(originalStatus);
                                    }
                                    data.setEditing(false);
                                    updateActionButtons();
                                }
                            } else {
                                String errorMsg = "Cannot update status";
                                if (editedShipment != null) {
                                    errorMsg = "Cannot change status to " + newStatus +
                                            ". Status transitions may be restricted.";
                                }
                                showError("Update Shipment Failed", errorMsg);

                                if (originalStatus != null) {
                                    data.setStatus(originalStatus);
                                }
                                data.setEditing(false);
                                updateActionButtons();
                            }

                            getTableView().refresh();
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        showError("Error", "An error occurred while saving: " + ex.getMessage());

                        if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                            ShipmentSummary data = getTableView().getItems().get(getIndex());
                            if (originalStatus != null) {
                                data.setStatus(originalStatus);
                            }
                            data.setEditing(false);
                            updateActionButtons();
                            getTableView().refresh();
                        }
                    }
                });

                cancelBtn.setOnAction(ev -> {
                    try {
                        if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                            ShipmentSummary data = getTableView().getItems().get(getIndex());
                            System.out.println("Canceling - Original status: " + originalStatus);

                            if (originalStatus != null) {
                                data.setStatus(originalStatus);
                                System.out.println("Reverted to: " + data.getStatus());
                            } else {
                                System.out.println("Warning: originalStatus is null! Attempting to revert from list.");
                                for (ShipmentSummary original : ShipmentList) {
                                    if (original.getId() == data.getId()) {
                                        data.setStatus(original.getStatus());
                                        break;
                                    }
                                }
                            }

                            data.setEditing(false);
                            updateActionButtons();
                            getTableView().refresh();
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        showError("Error", "An error occurred while canceling: " + ex.getMessage());
                    }
                });

                updateActionButtons();
            }

            private void updateActionButtons() {
                try {
                    if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                        ShipmentSummary data = getTableView().getItems().get(getIndex());
                        actionBox.getChildren().clear();
                        if (data.isEditing()) {
                            actionBox.getChildren().addAll(saveBtn, cancelBtn);
                        } else {
                            actionBox.getChildren().add(editBtn);
                        }
                    }
                } catch (Exception e) {
                    actionBox.getChildren().clear();
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0) {
                    setGraphic(null);
                } else {
                    updateActionButtons();
                    setGraphic(actionBox);
                }
            }
        });

        statusColumn.setCellFactory(param -> new TableCell<ShipmentSummary, String>() {
            private final ComboBox<Status> statusComboBox = new ComboBox<>();
            private final Label statusLabel = new Label();

            {
                statusComboBox.getItems().addAll(Status.values());
                statusComboBox.setStyle("-fx-font-size: 12px;");
                statusComboBox.setPrefWidth(150);
                statusLabel.setStyle("-fx-font-size: 12px; -fx-padding: 8 12; -fx-background-color: #f0f0f0; -fx-background-radius: 15; -fx-text-fill: #666;");
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    ShipmentSummary data = getTableRow().getItem();
                    Status actualStatus = data.getStatus();
                    String statusText = actualStatus != null ? actualStatus.toString() : "Unknown";

                    if (data.isEditing()) {
                        statusComboBox.setValue(actualStatus);
                        statusComboBox.setOnAction(event -> {
                            data.setStatus(statusComboBox.getValue());
                        });
                        setGraphic(statusComboBox);
                    } else {
                        statusLabel.setText(statusText);
                        setGraphic(statusLabel);
                    }
                }
            }
        });
    }

    private void updateOriginalShipmentData(ShipmentSummary updatedData) {
        for (ShipmentSummary original : ShipmentList) {
            if (original.getId() == updatedData.getId()) {
                original.setStatus(updatedData.getStatus());
                original.setStatusText(updatedData.getStatusText());
                break;
            }
        }
    }

    private void loadShipmentSummary() {
        try {
            if (currentCourier != null) {
                ShipmentList = dashboard.getSummaryByCourierId();
                if (ShipmentList == null) {
                    ShipmentList = FXCollections.observableArrayList();
                }
            } else {
                ShipmentList = FXCollections.observableArrayList();
            }
        } catch (Exception e) {
            System.err.println("Error loading shipment summary: " + e.getMessage());
            e.printStackTrace();
            ShipmentList = FXCollections.observableArrayList();
        }
        updateTableData();
    }

    private void updateTableData() {
        if (ShipmentList == null || ShipmentList.isEmpty()) {
            deliveryTable.setItems(FXCollections.observableArrayList());
            totalPages = 1;
            currentPage = 1;
            updatePageLabel();
            return;
        }

        totalPages = (int) Math.ceil((double) ShipmentList.size() / itemsPerPage);
        if (currentPage > totalPages) {
            currentPage = totalPages > 0 ? totalPages : 1;
        }

        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, ShipmentList.size());

        ObservableList<ShipmentSummary> pageData = FXCollections.observableArrayList();
        for (int i = startIndex; i < endIndex; i++) {
            pageData.add(ShipmentList.get(i));
        }

        deliveryTable.setItems(pageData);
        updatePageLabel();
    }

    private void setupPagination() {
        prevBtn.setOnAction(e -> handlePrevious());
        nextBtn.setOnAction(e -> handleNext());
    }

    private void updatePageLabel() {
        pageLabel.setText(currentPage + " of " + totalPages);
        prevBtn.setDisable(currentPage == 1);
        nextBtn.setDisable(currentPage == totalPages || totalPages <= 1);
    }

    @FXML
    private void handlePrevious() {
        if (currentPage > 1) {
            currentPage--;
            updateTableData();
        }
    }

    @FXML
    private void handleNext() {
        if (currentPage < totalPages) {
            currentPage++;
            updateTableData();
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void navigateToPage(MouseEvent event, String pageName) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/" + pageName);

            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene shipmentScene = new Scene(root, width, height);
            currentStage.setScene(shipmentScene);
            currentStage.setTitle("Delivora");

            System.out.println("Successfully navigated to profile page");

        } catch (IOException e) {
            showError("Navigation Error", "Gagal memuat halaman profile: " + e.getMessage());
        } catch (Exception e) {
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    // Navigation handlers
    @FXML
    private void handleDashboardClick(MouseEvent event) {
        //Already in Dashboard
    }

    @FXML
    private void handleProfileClick(MouseEvent event) {
        navigateToPage(event, "profile.fxml");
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

    public void cleanup() {
        if (notification != null) {
            notification.stopNotification();
        }
    }
}