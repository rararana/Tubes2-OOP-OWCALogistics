package com.labpro;

import javafx.animation.FadeTransition;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private TableView<DeliveryData> deliveryTable;
    @FXML private TableColumn<DeliveryData, String> idsColumn;
    @FXML private TableColumn<DeliveryData, String> receiverNameColumn;
    @FXML private TableColumn<DeliveryData, String> destinationColumn;
    @FXML private TableColumn<DeliveryData, String> statusColumn;
    @FXML private TableColumn<DeliveryData, Void> actionsColumn;

    @FXML private Label pageLabel;
    @FXML private Button prevBtn;
    @FXML private Button nextBtn;

    // Navigation menu items
    @FXML private HBox dashboardMenuItem;
    @FXML private HBox profileMenuItem;
    @FXML private HBox logoutMenuItem;

    private ObservableList<DeliveryData> deliveryList;
    private int currentPage = 1;
    private int totalPages = 2;
    private int itemsPerPage = 8;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        loadDeliveryData();
        setupPagination();
        updatePageLabel();
    }

    private void setupTableColumns() {
        idsColumn.setCellValueFactory(new PropertyValueFactory<>("ids"));
        receiverNameColumn.setCellValueFactory(new PropertyValueFactory<>("receiverName"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Setup actions column with Edit/Save/Cancel buttons
        actionsColumn.setCellFactory(param -> new TableCell<DeliveryData, Void>() {
            private final Button editBtn = new Button("EDIT");
            private final Button saveBtn = new Button("SAVE");
            private final Button cancelBtn = new Button("CANCEL");
            private final HBox actionBox = new HBox(10);
            private String originalStatus;

            {
                // Style buttons
                editBtn.setStyle("-fx-background-color: #4A90E2; -fx-text-fill: white; -fx-background-radius: 4; -fx-font-size: 11px; -fx-padding: 5 15;");
                saveBtn.setStyle("-fx-background-color: #5CB85C; -fx-text-fill: white; -fx-background-radius: 4; -fx-font-size: 11px; -fx-padding: 5 15;");
                cancelBtn.setStyle("-fx-background-color: #D9534F; -fx-text-fill: white; -fx-background-radius: 4; -fx-font-size: 11px; -fx-padding: 5 15;");

                actionBox.setAlignment(Pos.CENTER);
                actionBox.setPadding(new Insets(5));

                // Edit button action
                editBtn.setOnAction(e -> {
                    DeliveryData data = getTableView().getItems().get(getIndex());
                    originalStatus = data.getStatus();
                    data.setEditing(true);
                    updateActionButtons();
                    getTableView().refresh();
                });

                // Save button action
                saveBtn.setOnAction(e -> {
                    DeliveryData data = getTableView().getItems().get(getIndex());
                    data.setEditing(false);
                    updateActionButtons();
                    getTableView().refresh();
                });

                // Cancel button action
                cancelBtn.setOnAction(e -> {
                    DeliveryData data = getTableView().getItems().get(getIndex());
                    data.setStatus(originalStatus);
                    data.setEditing(false);
                    updateActionButtons();
                    getTableView().refresh();
                });

                updateActionButtons();
            }

            private void updateActionButtons() {
                if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                    DeliveryData data = getTableView().getItems().get(getIndex());
                    actionBox.getChildren().clear();
                    if (data.isEditing()) {
                        actionBox.getChildren().addAll(saveBtn, cancelBtn);
                    } else {
                        actionBox.getChildren().add(editBtn);
                    }
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    updateActionButtons();
                    setGraphic(actionBox);
                }
            }
        });

        // Custom cell factory for status column to show ComboBox when editing
        statusColumn.setCellFactory(param -> new TableCell<DeliveryData, String>() {
            private final ComboBox<String> statusComboBox = new ComboBox<>();
            private final Label statusLabel = new Label();

            {
                statusComboBox.getItems().addAll("Waiting Confirmation", "In Transit", "Delivered", "Cancelled");
                statusComboBox.setStyle("-fx-font-size: 12px;");
                statusComboBox.setPrefWidth(150);

                statusLabel.setStyle("-fx-font-size: 12px; -fx-padding: 8 12; -fx-background-color: #f0f0f0; -fx-background-radius: 15; -fx-text-fill: #666;");

                // Handle combo box selection
                statusComboBox.setOnAction(e -> {
                    if (getTableRow() != null && getTableRow().getItem() != null) {
                        DeliveryData data = getTableRow().getItem();
                        data.setStatus(statusComboBox.getValue());
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    TableRow<DeliveryData> row = getTableRow();
                    if (row != null && row.getItem() != null) {
                        DeliveryData data = row.getItem();
                        if (data.isEditing()) {
                            // Show ComboBox when editing
                            statusComboBox.setValue(item);
                            setGraphic(statusComboBox);
                        } else {
                            // Show Label when not editing
                            statusLabel.setText(item);
                            setGraphic(statusLabel);
                        }
                    }
                }
            }
        });
    }

    private void loadDeliveryData() {
        deliveryList = FXCollections.observableArrayList();

        // Sample data
        for (int i = 1; i <= 16; i++) {
            deliveryList.add(new DeliveryData(
                    "123456789101",
                    "Lorem Ipsum",
                    "Jln. Ganesa No. 10, Bandung",
                    "Waiting Confirmation"
            ));
        }

        updateTableData();
    }

    private void updateTableData() {
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, deliveryList.size());

        ObservableList<DeliveryData> pageData = FXCollections.observableArrayList();
        for (int i = startIndex; i < endIndex; i++) {
            pageData.add(deliveryList.get(i));
        }

        deliveryTable.setItems(pageData);
    }

    private void setupPagination() {
        totalPages = (int) Math.ceil((double) deliveryList.size() / itemsPerPage);

        prevBtn.setOnAction(e -> handlePrevious());
        nextBtn.setOnAction(e -> handleNext());
    }

    private void updatePageLabel() {
        pageLabel.setText(currentPage + " of " + totalPages);
        prevBtn.setDisable(currentPage == 1);
        nextBtn.setDisable(currentPage == totalPages);
    }

    @FXML
    private void handlePrevious() {
        if (currentPage > 1) {
            currentPage--;
            updateTableData();
            updatePageLabel();
        }
    }

    @FXML
    private void handleNext() {
        if (currentPage < totalPages) {
            currentPage++;
            updateTableData();
            updatePageLabel();
        }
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
                System.out.println("User logged out");
                navigateToPage(event, "login.fxml");
                //System.exit(0);
            }
        });
    }

    // DeliveryData class
    public static class DeliveryData {
        private final SimpleStringProperty ids;
        private final SimpleStringProperty receiverName;
        private final SimpleStringProperty destination;
        private final SimpleStringProperty status;
        private boolean editing = false;

        public DeliveryData(String ids, String receiverName, String destination, String status) {
            this.ids = new SimpleStringProperty(ids);
            this.receiverName = new SimpleStringProperty(receiverName);
            this.destination = new SimpleStringProperty(destination);
            this.status = new SimpleStringProperty(status);
        }

        public String getIds() { return ids.get(); }
        public void setIds(String ids) { this.ids.set(ids); }
        public SimpleStringProperty idsProperty() { return ids; }

        public String getReceiverName() { return receiverName.get(); }
        public void setReceiverName(String receiverName) { this.receiverName.set(receiverName); }
        public SimpleStringProperty receiverNameProperty() { return receiverName; }

        public String getDestination() { return destination.get(); }
        public void setDestination(String destination) { this.destination.set(destination); }
        public SimpleStringProperty destinationProperty() { return destination; }

        public String getStatus() { return status.get(); }
        public void setStatus(String status) { this.status.set(status); }
        public SimpleStringProperty statusProperty() { return status; }

        public boolean isEditing() { return editing; }
        public void setEditing(boolean editing) { this.editing = editing; }
    }
}