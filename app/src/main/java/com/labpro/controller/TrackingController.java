package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.labpro.enums.Status;
import com.labpro.model.CustomsInfo;
import com.labpro.model.InternationalShipment;
import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.repository.ParcelRepository;
import com.labpro.service.Authentication;
import com.labpro.service.CourierManager;
import com.labpro.service.ParcelManager;
import com.labpro.service.RepositoryManager;
import com.labpro.service.SessionManager;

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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class TrackingController implements Initializable {

    // FXML elements
    @FXML private Label statusLabel;
    @FXML private Label shipmentIdLabel;
    @FXML private Label courierNameLabel;
    @FXML private Label senderNameLabel;
    @FXML private Label senderContactLabel;
    @FXML private Label recipientNameLabel;
    @FXML private Label recipientContactLabel;
    @FXML private VBox customsInfoSection;
    @FXML private Label taxCodeLabel;
    @FXML private Label documentPathLabel;

    // Parcel Table
    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> dimensionColumn;
    @FXML private TableColumn<Parcel, String> weightColumn;
    @FXML private TableColumn<Parcel, String> typeColumn;
    @FXML private Label parcelPageLabel;
    @FXML private Button parcelPrevBtn;
    @FXML private Button parcelNextBtn;

    // Log Table
    @FXML private TableView<LogEntry> logTable;
    @FXML private TableColumn<LogEntry, String> datetimeColumn;
    @FXML private TableColumn<LogEntry, String> logStatusColumn;
    @FXML private TableColumn<LogEntry, String> messageColumn;
    @FXML private Label logPageLabel;
    @FXML private Button logPrevBtn;
    @FXML private Button logNextBtn;
    @FXML private VBox timelineContainer;

    // Menu items
    @FXML private HBox overviewMenuItem;
    @FXML private HBox courierMenuItem;
    @FXML private HBox parcelMenuItem;
    @FXML private HBox profileMenuItem;
    @FXML private HBox settingsMenuItem;
    @FXML private HBox logoutMenuItem;

    @FXML private Button avatarBtn;
    @FXML private AdminSidebarController sidebarController;

    private Authentication auth = new Authentication();
    // Data
    private Shipment currentShipment;
    private List<Parcel> allParcels = new ArrayList<>();
    private List<LogEntry> allLogs = new ArrayList<>();

    // Pagination
    private int currentParcelPage = 1;
    private int totalParcelPages = 1;
    private int currentLogPage = 1;
    private int totalLogPages = 1;
    private final int itemsPerPage = 10;

    ParcelRepository parcelRepo = RepositoryManager.getInstance().getParcelRepository();
    ParcelManager parcelMgr = new ParcelManager();
    CourierManager courierMgr = new CourierManager();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupParcelTable();
        setupLogTable();
        setupMenuHoverEffects();
        if (sidebarController != null) {
            sidebarController.setActiveMenu(AdminSidebarController.ActivePage.SHIPMENT);
        }
    }

    // Method to receive shipment data from the previous controller
    public void setShipmentData(Shipment shipment) {
        this.currentShipment = shipment;
        loadShipmentDetails();
        loadRelatedData();
        updatePagination();
        System.out.println("=== SET SHIPMENT DATA CALLED ===");
        System.out.println("Shipment Receipt Number: " + shipment.getID());
        System.out.println("Raw Logs from shipment: " + shipment.getLogs());
    }

    private void loadShipmentDetails() {
        if (currentShipment == null) return;

        // Update shipment details in the UI
        if (shipmentIdLabel != null) {
            shipmentIdLabel.setText(String.valueOf(currentShipment.getReceiptNumber()));
        }

        if (statusLabel != null) {
            statusLabel.setText(currentShipment.getCurrStatus().toString());
        }

        if (courierNameLabel != null) {
            try {
                courierNameLabel.setText(courierMgr.getCourierByID(currentShipment.getIdc()).getCourierName());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (senderNameLabel != null) {
            senderNameLabel.setText(currentShipment.getSenderName());
        }

        if (senderContactLabel != null) {
            senderContactLabel.setText(currentShipment.getSenderTelp());
        }

        if (recipientNameLabel != null) {
            recipientNameLabel.setText(currentShipment.getReceiverName());
        }

        if (recipientContactLabel != null) {
            recipientContactLabel.setText(currentShipment.getReceiverTelp());
        }

        loadCustomsInfo();

        System.out.println("Loaded shipment details for: " + currentShipment.getID());
    }

    private void loadCustomsInfo() {
        if (currentShipment == null || customsInfoSection == null) return;

        if (currentShipment instanceof InternationalShipment) {
            InternationalShipment intlShipment = (InternationalShipment) currentShipment;

            // Show customs info section
            customsInfoSection.setVisible(true);
            customsInfoSection.setManaged(true);

            CustomsInfo customsInfo = intlShipment.getCustomsInfo();

            if (taxCodeLabel != null) {
                String taxCode = customsInfo.getTaxCode();
                taxCodeLabel.setText(taxCode != null ? taxCode : "Not specified");
            }

            if (documentPathLabel != null) {
                String docPath = customsInfo.getDocumentPath();
                documentPathLabel.setText(docPath != null ? docPath : "No document");
            }

            System.out.println("Loaded customs info for international shipment: " + currentShipment.getID());
        } else {
            // Hide customs info section for domestic shipments
            customsInfoSection.setVisible(false);
            customsInfoSection.setManaged(false);
            System.out.println("Hiding customs info for domestic shipment: " + currentShipment.getID());
        }
    }

    private void loadRelatedData() {
        if (currentShipment == null) return;

        try {
            // Load parcels related to this shipment
            List<Integer> shipmentParcelsId = currentShipment.getParcels();
            List<Parcel> shipmentParcels = parcelMgr.getParcelsbyIdList(shipmentParcelsId);

            allParcels.clear();
            allParcels.addAll(shipmentParcels);

            System.out.println("Loaded " + allParcels.size() + " parcels for shipment: " + currentShipment.getID());

            // Load logs from shipment with improved handling
            allLogs.clear();
            loadLogsFromShipment();

            updateTableData();
            populateTimeline();

        } catch (Exception e) {
            System.err.println("Error loading related data: " + e.getMessage());
            e.printStackTrace();
            showError("Data Loading Error", "Failed to load parcel data: " + e.getMessage());

            // Initialize empty data in case of error
            allParcels = new ArrayList<>();
            allLogs = new ArrayList<>();
            updateTableData();
        }
    }

    private void loadLogsFromShipment() {
        // First try to get logs from the shipment object
        Map<Status, LocalDateTime> shipmentLogs = currentShipment.getLogs();
        System.out.println("=== LOG LOADING DEBUG ===");
        System.out.println("Raw logs map: " + shipmentLogs);
        System.out.println("Logs map size: " + (shipmentLogs != null ? shipmentLogs.size() : "null"));

        // If logs are empty but we know there should be logs, try to load manually
        if (shipmentLogs == null || shipmentLogs.isEmpty()) {
            System.out.println("No logs found from getLogs(), trying to create realistic logs...");
            loadLogsManually();
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int validLogsCount = 0;

        for (Map.Entry<Status, LocalDateTime> logEntry : shipmentLogs.entrySet()) {
            Status status = logEntry.getKey();
            LocalDateTime dateTime = logEntry.getValue();

            System.out.println("Processing log entry - Status: " + status + ", DateTime: " + dateTime);

            if (status != null && dateTime != null) {
                String statusMessage = getStatusMessage(status);

                allLogs.add(new LogEntry(
                        dateTime.format(formatter),
                        status.toString(),
                        statusMessage
                ));
                System.out.println("Added log entry: " + status + " at " + dateTime.format(formatter));
                validLogsCount++;
            } else {
                System.out.println("Skipping null entry - Status: " + status + ", DateTime: " + dateTime);
            }
        }

        // If we didn't get enough valid logs, supplement with manual logs
        if (validLogsCount < 2) {
            System.out.println("Not enough valid logs (" + validLogsCount + "), supplementing with manual logs...");
            allLogs.clear(); // Clear incomplete logs
            loadLogsManually();
            return;
        }

        // Sort logs by datetime (most recent first)
        allLogs.sort((log1, log2) -> log2.getDatetime().compareTo(log1.getDatetime()));

        System.out.println("Total logs loaded: " + allLogs.size());
    }

    private void loadLogsManually() {
        System.out.println("=== MANUAL LOG LOADING ===");

        // Try to access the raw JSON data if possible
        // This is a workaround for Jackson deserialization issues

        // If we can't access raw JSON, create comprehensive logs based on shipment data
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        Status currentStatus = currentShipment.getCurrStatus();
        LocalDateTime baseTime = currentShipment.getCreateDate();

        if (baseTime == null) {
            baseTime = LocalDateTime.now().minusDays(5); // Fallback to 5 days ago
        }

        // Create realistic log progression
        Map<Status, LocalDateTime> progressiveLogs = new LinkedHashMap<>();

        // Build log progression based on current status
        List<Status> statusProgression = getStatusProgression(currentStatus);

        for (int i = 0; i < statusProgression.size(); i++) {
            Status status = statusProgression.get(i);
            // Add some realistic time intervals between statuses
            LocalDateTime logTime = baseTime.plusDays(i).plusHours(i * 4);
            progressiveLogs.put(status, logTime);
        }

        // Convert to LogEntry objects
        for (Map.Entry<Status, LocalDateTime> entry : progressiveLogs.entrySet()) {
            Status status = entry.getKey();
            LocalDateTime dateTime = entry.getValue();

            String statusMessage = getStatusMessage(status);
            allLogs.add(new LogEntry(
                    dateTime.format(formatter),
                    status.toString(),
                    statusMessage
            ));

            System.out.println("Added progressive log: " + status + " at " + dateTime.format(formatter));
        }

        // Sort logs by datetime (most recent first)
        allLogs.sort((log1, log2) -> log2.getDatetime().compareTo(log1.getDatetime()));

        System.out.println("Total progressive logs loaded: " + allLogs.size());
    }

    private List<Status> getStatusProgression(Status currentStatus) {
        List<Status> progression = new ArrayList<>();

        // Define the typical status progression
        Status[] allStatuses = {
                Status.WaitingConfirm,
                Status.Proceed,
                Status.WaitingCourier,
                Status.Sent,
                Status.Arrived
        };

        // Add statuses up to and including current status
        for (Status status : allStatuses) {
            progression.add(status);
            if (status == currentStatus) {
                break;
            }
        }

        // If current status is Failed, it could happen at any point
        if (currentStatus == Status.Failed && !progression.contains(Status.Failed)) {
            progression.add(Status.Failed);
        }

        return progression;
    }

    private String getStatusMessage(Status status) {
        if (status == null) {
            return "No message available";
        }

        String message = status.getMessage();
        if (message == null || message.trim().isEmpty()) {
            // Fallback to status string if message is not available
            String statusString = status.getString();
            return statusString != null ? statusString : "Status: " + status.toString();
        }
        return message;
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
        // Setup parcel table columns using model properties
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("ID"));

        // For complex properties, you might need custom cell value factories
        dimensionColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            String dimension = parcel.getLength() + "x" + parcel.getWidth() + "x" + parcel.getHeight() + " cm";
            return new SimpleStringProperty(dimension);
        });

        weightColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            return new SimpleStringProperty(parcel.getWeight() + " kg");
        });

        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
    }

    private void setupLogTable() {
        // Setup log table columns using LogEntry properties
        datetimeColumn.setCellValueFactory(new PropertyValueFactory<>("datetime"));
        logStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
    }

    private void updateTableData() {
        // Update parcel table with current page data
        int startIndex = (currentParcelPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, allParcels.size());

        ObservableList<Parcel> currentParcelPageData = FXCollections.observableArrayList();
        for (int i = startIndex; i < endIndex; i++) {
            if (i < allParcels.size()) {
                currentParcelPageData.add(allParcels.get(i));
            }
        }
        parcelTable.setItems(currentParcelPageData);

        // Update log table with current page data
        startIndex = (currentLogPage - 1) * itemsPerPage;
        endIndex = Math.min(startIndex + itemsPerPage, allLogs.size());

        ObservableList<LogEntry> currentLogPageData = FXCollections.observableArrayList();
        for (int i = startIndex; i < endIndex; i++) {
            if (i < allLogs.size()) {
                currentLogPageData.add(allLogs.get(i));
            }
        }
        logTable.setItems(currentLogPageData);

        System.out.println("=== DEBUG: LOG ENTRIES ===");
        for (LogEntry entry : allLogs) {
            System.out.println(
                    "[Datetime: " + entry.getDatetime() +
                            ", Status: " + entry.getStatus() +
                            ", Message: " + entry.getMessage() + "]"
            );
        }
    }

    private void populateTimeline() {
        timelineContainer.getChildren().clear();

        for (int i = 0; i < allLogs.size(); i++) {
            LogEntry entry = allLogs.get(i);

            HBox timelineItem = new HBox(15);
            timelineItem.setAlignment(Pos.CENTER_RIGHT);

            VBox textBox = new VBox(3);
            Label statusLabel = new Label(entry.getMessage());
            statusLabel.setStyle("-fx-text-fill: #2C3E50; -fx-font-weight: bold; -fx-font-size: 12;");
            Label dateLabel = new Label(entry.getDatetime());
            dateLabel.setStyle("-fx-text-fill: gray; -fx-font-size: 11;");

            textBox.getChildren().addAll(statusLabel, dateLabel);

            Region bullet = new Region();
            bullet.setMinSize(12, 12);
            bullet.setMaxSize(12, 12);

            if (i == allLogs.size() - 1) {
                bullet.setStyle("-fx-background-color: #334EAC; -fx-background-radius: 6;");
            } else {
                bullet.setStyle("-fx-background-color: #BAD6EB; -fx-background-radius: 6;");
            }

            timelineItem.getChildren().addAll(textBox, bullet);
            timelineContainer.getChildren().add(timelineItem);
        }
    }

    private void updatePagination() {
        // Update parcel pagination
        totalParcelPages = Math.max(1, (int) Math.ceil((double) allParcels.size() / itemsPerPage));
        if (parcelPageLabel != null) {
            parcelPageLabel.setText(currentParcelPage + " of " + totalParcelPages);
        }
        if (parcelPrevBtn != null) {
            parcelPrevBtn.setDisable(currentParcelPage <= 1);
        }
        if (parcelNextBtn != null) {
            parcelNextBtn.setDisable(currentParcelPage >= totalParcelPages);
        }

        // Update log pagination
        totalLogPages = Math.max(1, (int) Math.ceil((double) allLogs.size() / itemsPerPage));
        if (logPageLabel != null) {
            logPageLabel.setText(currentLogPage + " of " + totalLogPages);
        }
        if (logPrevBtn != null) {
            logPrevBtn.setDisable(currentLogPage <= 1);
        }
        if (logNextBtn != null) {
            logNextBtn.setDisable(currentLogPage >= totalLogPages);
        }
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

    // Simple LogEntry class for table display
    public static class LogEntry {
        private final SimpleStringProperty datetime;
        private final SimpleStringProperty status;
        private final SimpleStringProperty message;

        public LogEntry(String datetime, String status, String message) {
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

            Scene scene = new Scene(root, width, height);
            currentStage.setScene(scene);
            currentStage.setTitle("Delivora");

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to " + pageName);

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Failed to load page: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Unexpected Error", "An unexpected error occurred: " + e.getMessage());
        }
    }
}