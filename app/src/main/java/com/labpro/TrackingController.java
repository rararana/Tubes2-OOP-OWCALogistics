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
import javafx.scene.layout.HBox;
import javafx.scene.input.MouseEvent;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class TrackingController implements Initializable {

    // FXML elements
    @FXML private Label statusLabel;
    @FXML private Label shipmentIdLabel;
    @FXML private Label courierNameLabel;
    @FXML private Label senderNameLabel;
    @FXML private Label senderContactLabel;
    @FXML private Label recipientNameLabel;
    @FXML private Label recipientContactLabel;

    // Parcel Table
    @FXML private TableView<ParcelItem> parcelTable;
    @FXML private TableColumn<ParcelItem, String> parcelIdColumn;
    @FXML private TableColumn<ParcelItem, String> dimensionColumn;
    @FXML private TableColumn<ParcelItem, String> weightColumn;
    @FXML private TableColumn<ParcelItem, String> typeColumn;
    @FXML private TableColumn<ParcelItem, String> parcelActionsColumn;
    @FXML private Label parcelPageLabel;
    @FXML private Button parcelPrevBtn;
    @FXML private Button parcelNextBtn;

    // Log Table
    @FXML private TableView<LogItem> logTable;
    @FXML private TableColumn<LogItem, String> datetimeColumn;
    @FXML private TableColumn<LogItem, String> logStatusColumn;
    @FXML private TableColumn<LogItem, String> messageColumn;
    @FXML private Label logPageLabel;
    @FXML private Button logPrevBtn;
    @FXML private Button logNextBtn;

    // Menu items
    @FXML private HBox overviewMenuItem;
    @FXML private HBox courierMenuItem;
    @FXML private HBox parcelMenuItem;
    @FXML private HBox profileMenuItem;
    @FXML private HBox settingsMenuItem;
    @FXML private HBox logoutMenuItem;

    @FXML private Button avatarBtn;

    // Data
    private ObservableList<ParcelItem> parcelData = FXCollections.observableArrayList();
    private ObservableList<LogItem> logData = FXCollections.observableArrayList();

    // Pagination
    private int currentParcelPage = 1;
    private int totalParcelPages = 2;
    private int currentLogPage = 1;
    private int totalLogPages = 2;
    private final int itemsPerPage = 10;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupParcelTable();
        setupLogTable();
        loadSampleData();
        updatePagination();
        setupMenuHoverEffects();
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

    private void setupParcelTable() {
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dimensionColumn.setCellValueFactory(new PropertyValueFactory<>("dimension"));
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        // Setup actions column
        parcelActionsColumn.setCellFactory(col -> new TableCell<ParcelItem, String>() {
            private final Button editBtn = new Button("✏");
            private final Button deleteBtn = new Button("🗑");
            private final HBox actionBox = new HBox(5, editBtn, deleteBtn);

            {
                editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: gray; -fx-background-radius: 4; -fx-min-width: 30; -fx-min-height: 25;");
                deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: gray; -fx-background-radius: 4; -fx-min-width: 30; -fx-min-height: 25;");

                editBtn.setOnAction(e -> {
                    ParcelItem item = getTableView().getItems().get(getIndex());
                    handleEditParcel(item);
                });

                deleteBtn.setOnAction(e -> {
                    ParcelItem item = getTableView().getItems().get(getIndex());
                    handleDeleteParcel(item);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(actionBox);
                }
            }
        });
    }

    private void setupLogTable() {
        datetimeColumn.setCellValueFactory(new PropertyValueFactory<>("datetime"));
        logStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
    }

    private void loadSampleData() {
        // Load sample parcel data
        parcelData.addAll(
                new ParcelItem("P001", "30x20x15 cm", "2.5 kg", "Electronics"),
                new ParcelItem("P002", "25x25x10 cm", "1.8 kg", "Documents"),
                new ParcelItem("P003", "40x30x20 cm", "5.2 kg", "Clothing"),
                new ParcelItem("P004", "15x15x15 cm", "0.8 kg", "Books"),
                new ParcelItem("P005", "35x25x12 cm", "3.1 kg", "Accessories"),
                new ParcelItem("P006", "20x20x20 cm", "2.2 kg", "Electronics"),
                new ParcelItem("P007", "45x35x25 cm", "7.5 kg", "Tools"),
                new ParcelItem("P008", "12x8x5 cm", "0.3 kg", "Jewelry"),
                new ParcelItem("P009", "50x40x30 cm", "12.8 kg", "Sports Equipment"),
                new ParcelItem("P010", "18x12x8 cm", "1.1 kg", "Cosmetics")
        );

        // Load sample log data
        logData.addAll(
                new LogItem("2025-05-27 08:00:00", "Package Received", "Package received at origin facility"),
                new LogItem("2025-05-27 08:30:00", "In Transit", "Package departed origin facility"),
                new LogItem("2025-05-27 12:15:00", "In Transit", "Package arrived at sorting facility"),
                new LogItem("2025-05-27 14:45:00", "In Transit", "Package departed sorting facility"),
                new LogItem("2025-05-27 16:20:00", "Out for Delivery", "Package out for delivery"),
                new LogItem("2025-05-27 18:30:00", "Delivered", "Package delivered successfully"),
                new LogItem("2025-05-27 09:00:00", "Processing", "Package being processed"),
                new LogItem("2025-05-27 10:30:00", "Quality Check", "Package quality check completed"),
                new LogItem("2025-05-27 11:15:00", "Packaging", "Package repackaging completed"),
                new LogItem("2025-05-27 13:45:00", "Loading", "Package loaded onto delivery vehicle")
        );

        updateTableData();
    }

    private void updateTableData() {
        // Update parcel table with current page data
        int startIndex = (currentParcelPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, parcelData.size());
        ObservableList<ParcelItem> currentParcelPage = FXCollections.observableArrayList(
                parcelData.subList(startIndex, endIndex)
        );
        parcelTable.setItems(currentParcelPage);

        // Update log table with current page data
        startIndex = (currentLogPage - 1) * itemsPerPage;
        endIndex = Math.min(startIndex + itemsPerPage, logData.size());
        ObservableList<LogItem> currentLogPage = FXCollections.observableArrayList(
                logData.subList(startIndex, endIndex)
        );
        logTable.setItems(currentLogPage);
    }

    private void updatePagination() {
        // Update parcel pagination
        totalParcelPages = (int) Math.ceil((double) parcelData.size() / itemsPerPage);
        parcelPageLabel.setText(currentParcelPage + " of " + totalParcelPages);
        parcelPrevBtn.setDisable(currentParcelPage <= 1);
        parcelNextBtn.setDisable(currentParcelPage >= totalParcelPages);

        // Update log pagination
        totalLogPages = (int) Math.ceil((double) logData.size() / itemsPerPage);
        logPageLabel.setText(currentLogPage + " of " + totalLogPages);
        logPrevBtn.setDisable(currentLogPage <= 1);
        logNextBtn.setDisable(currentLogPage >= totalLogPages);
    }

    // Parcel pagination handlers
    @FXML
    private void handleParcelPrevious() {
        if (currentParcelPage > 1) {
            currentParcelPage--;
            updateTableData();
            updatePagination();
        }
    }

    @FXML
    private void handleParcelNext() {
        if (currentParcelPage < totalParcelPages) {
            currentParcelPage++;
            updateTableData();
            updatePagination();
        }
    }

    // Log pagination handlers
    @FXML
    private void handleLogPrevious() {
        if (currentLogPage > 1) {
            currentLogPage--;
            updateTableData();
            updatePagination();
        }
    }

    @FXML
    private void handleLogNext() {
        if (currentLogPage < totalLogPages) {
            currentLogPage++;
            updateTableData();
            updatePagination();
        }
    }

    // Parcel action handlers
    private void handleEditParcel(ParcelItem item) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Edit Parcel");
        alert.setHeaderText("Edit Parcel: " + item.getId());
        alert.setContentText("Edit functionality would be implemented here.");
        alert.showAndWait();
    }

    private void handleDeleteParcel(ParcelItem item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Parcel");
        alert.setHeaderText("Delete Parcel: " + item.getId());
        alert.setContentText("Are you sure you want to delete this parcel?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                parcelData.remove(item);
                updateTableData();
                updatePagination();
            }
        });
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

    private void navigateToShipment(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/shipment.fxml");

            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene shipmentScene = new Scene(root, width, height);
            currentStage.setScene(shipmentScene);
            currentStage.setTitle("Delivora - Shipment Management");

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to shipment page");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman shipment: " + e.getMessage());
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

    // Menu navigation handlers
    @FXML
    private void handleOverviewClick(MouseEvent event) {
        System.out.println("Navigate to Overview");
        navigateToOverview(event);
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        System.out.println("Navigate to Shipment");
        //navigateToShipment(event);
    }

    @FXML
    private void handleCourierClick(MouseEvent event) {
        System.out.println("Navigate to Courier");
        navigateToCourier(event);
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        System.out.println("Navigate to Parcel");
        navigateToParcel(event);
    }

    @FXML
    private void handleProfileClick(MouseEvent event) {
        System.out.println("Navigate to Profile");
        navigateToProfile(event);
    }

    @FXML
    private void handleSettingsClick(MouseEvent event) {
        System.out.println("Navigate to Settings");
        // Implementation for navigation to settings page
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
                // Implementation for logout functionality
                System.exit(0);
            }
        });
    }

    // Model classes
    public static class ParcelItem {
        private final SimpleStringProperty id;
        private final SimpleStringProperty dimension;
        private final SimpleStringProperty weight;
        private final SimpleStringProperty type;

        public ParcelItem(String id, String dimension, String weight, String type) {
            this.id = new SimpleStringProperty(id);
            this.dimension = new SimpleStringProperty(dimension);
            this.weight = new SimpleStringProperty(weight);
            this.type = new SimpleStringProperty(type);
        }

        public String getId() { return id.get(); }
        public void setId(String id) { this.id.set(id); }
        public SimpleStringProperty idProperty() { return id; }

        public String getDimension() { return dimension.get(); }
        public void setDimension(String dimension) { this.dimension.set(dimension); }
        public SimpleStringProperty dimensionProperty() { return dimension; }

        public String getWeight() { return weight.get(); }
        public void setWeight(String weight) { this.weight.set(weight); }
        public SimpleStringProperty weightProperty() { return weight; }

        public String getType() { return type.get(); }
        public void setType(String type) { this.type.set(type); }
        public SimpleStringProperty typeProperty() { return type; }
    }

    public static class LogItem {
        private final SimpleStringProperty datetime;
        private final SimpleStringProperty status;
        private final SimpleStringProperty message;

        public LogItem(String datetime, String status, String message) {
            this.datetime = new SimpleStringProperty(datetime);
            this.status = new SimpleStringProperty(status);
            this.message = new SimpleStringProperty(message);
        }

        public String getDatetime() { return datetime.get(); }
        public void setDatetime(String datetime) { this.datetime.set(datetime); }
        public SimpleStringProperty datetimeProperty() { return datetime; }

        public String getStatus() { return status.get(); }
        public void setStatus(String status) { this.status.set(status); }
        public SimpleStringProperty statusProperty() { return status; }

        public String getMessage() { return message.get(); }
        public void setMessage(String message) { this.message.set(message); }
        public SimpleStringProperty messageProperty() { return message; }
    }
}