package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import com.labpro.model.Courier;
import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
import com.labpro.plugin.ParcelStatusAnalyticsPlugin;
import com.labpro.plugin.ParcelTypeAnalyticsPlugin;
import com.labpro.plugin.Plugin;
import com.labpro.plugin.PluginLoader;
import com.labpro.plugin.ShipmentStatusAnalyticsPlugin;
import com.labpro.plugin.ShipmentTypeAnalyticsPlugin;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.Authentication;
import com.labpro.service.RepositoryManager;
import com.labpro.service.SessionManager;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class OverviewController implements Initializable {

    @FXML
    private HBox statisticsBox;

    @FXML
    private Label placeholderLabel;

    @FXML
    private Label totalShipmentLabel;

    @FXML
    private Label totalCourierLabel;

    @FXML
    private Label totalParcelLabel;

    @FXML
    private Label currentTimeLabel;

    @FXML
    private Circle userAvatar;

    @FXML
    private VBox shipmentCard;

    @FXML
    private VBox courierCard;

    @FXML
    private VBox parcelCard;

    @FXML
    private VBox timeCard;

    @FXML
    private VBox recentShipmentList;

    // Menu Items
    @FXML
    private HBox overviewMenuItem;

    @FXML
    private HBox shipmentMenuItem;

    @FXML
    private HBox courierMenuItem;

    @FXML
    private HBox parcelMenuItem;

    @FXML
    private HBox settingsMenuItem;

    @FXML
    private HBox logoutMenuItem;

    @FXML
    private AdminSidebarController sidebarController;

    private final Authentication auth = new Authentication();
    // Data properties
    private int totalShipments;
    private int totalCouriers;
    private int totalParcels;
    private Timeline clockTimeline;

    // Sample data for recent shipments
    private ObservableList<Shipment> recentShipments;
    private List<Node> pluginWidgets = new ArrayList<>();
    private int currentPluginIndex = 0;

    private final Button nextButton = new Button("Next");
    private final Button prevButton = new Button("Previous");
    private final HBox pluginDisplayBox = new HBox(10); // 10px spacing

    private ParcelRepository parcelRepo = RepositoryManager.getInstance().getParcelRepository();
    private CourierRepository courierRepo = RepositoryManager.getInstance().getCourierRepository();
    private ShipmentRepository shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeData();
        setupClock();
        loadRecentShipments();
        setupMenuHoverEffects();
        loadPluginWidget();
        setupNavigationButtons();
        showCurrentPlugin();
        if (sidebarController != null) {
            sidebarController.setActiveMenu(AdminSidebarController.ActivePage.OVERVIEW);
        }
    }

    private void setupNavigationButtons() {
        pluginDisplayBox.setAlignment(Pos.CENTER);
        pluginDisplayBox.getChildren().addAll(prevButton, new Pane(), nextButton);
        HBox.setHgrow(pluginDisplayBox.getChildren().get(1), Priority.ALWAYS); // Expand center

        prevButton.setOnAction(e -> showPreviousPlugin());
        nextButton.setOnAction(e -> showNextPlugin());
    }

    private void loadPluginWidget() {
        System.out.println("DEBUG MASUK LOAD PLUGIN WIDGET");
        pluginWidgets.clear();
        for (Plugin plugin : PluginLoader.getAllPlugins()) {
            if (plugin instanceof ShipmentStatusAnalyticsPlugin ||
                    plugin instanceof ShipmentTypeAnalyticsPlugin ||
                    plugin instanceof ParcelStatusAnalyticsPlugin ||
                    plugin instanceof ParcelTypeAnalyticsPlugin) {
                Node widget = plugin.getWidget();
                pluginWidgets.add(widget);
            }
        }

        // No AnalyticPlugin found, show the label
        if (!statisticsBox.getChildren().contains(placeholderLabel)) {
            statisticsBox.getChildren().clear();
            statisticsBox.getChildren().add(placeholderLabel);
        }
    }

    private void showCurrentPlugin() {
        statisticsBox.getChildren().clear();

        if (!pluginWidgets.isEmpty()) {
            Node chartWidget = pluginWidgets.get(currentPluginIndex);

            // Replace center of pluginDisplayBox
            pluginDisplayBox.getChildren().set(1, chartWidget);
            HBox.setHgrow(chartWidget, Priority.ALWAYS);

            statisticsBox.getChildren().add(pluginDisplayBox);
        } else {
            statisticsBox.getChildren().add(placeholderLabel);
        }
    }

    private void showNextPlugin() {
        if (pluginWidgets.isEmpty()) return;
        currentPluginIndex = (currentPluginIndex + 1) % pluginWidgets.size();
        showCurrentPlugin();
    }

    private void showPreviousPlugin() {
        if (pluginWidgets.isEmpty()) return;
        currentPluginIndex = (currentPluginIndex - 1 + pluginWidgets.size()) % pluginWidgets.size();
        showCurrentPlugin();
    }

    private int getTotalShipments(){
        try{
            ObservableList<com.labpro.model.Shipment> repoShipments = shipmentRepo.findAll();
            return repoShipments.size();
        } catch (IOException exception){
            System.err.println("Error loading shipment data: " + exception.getMessage());
            exception.printStackTrace();
            return -1;
        }
    }

    private int getTotalCouriers(){
        try{
            ObservableList<Courier> repoCouriers = courierRepo.findAll();
            return repoCouriers.size();
        } catch (IOException exception){
            System.err.println("Error loading shipment data: " + exception.getMessage());
            exception.printStackTrace();
            return -1;
        }
    }

    private int getTotalParcels(){
        try{
            ObservableList<Parcel> repoParcels = parcelRepo.findAll();
            return repoParcels.size();
        } catch (IOException exception){
            System.err.println("Error loading shipment data: " + exception.getMessage());
            exception.printStackTrace();
            return -1;
        }
    }

    private void initializeData() {
        // Ganti dari database nanti
        totalShipments = getTotalShipments();
        totalCouriers = getTotalCouriers();
        totalParcels = getTotalParcels();
        updateStatistics();
    }

    private void setupClock() {
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateTime()));
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();
        updateTime();
    }

    private void updateTime() {
        LocalTime now = LocalTime.now();
        String timeString = now.format(DateTimeFormatter.ofPattern("HH:mm"));
        currentTimeLabel.setText(timeString);
    }

    private void loadRecentShipments() {
        try{
            System.out.println("DEBUG: Load Recent Shipment it's here!");
            recentShipments = FXCollections.observableArrayList(shipmentRepo.findAll().stream()
                    .sorted(Comparator.comparing(Shipment::getCreateDate).reversed())
                    .limit(7)
                    .collect(Collectors.toList()));
            recentShipmentList.getChildren().clear();
            for (Shipment shipment : recentShipments) {
                VBox shipmentBox = new VBox(3);
                shipmentBox.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-padding: 12;");

                Label receiptLabel = new Label("#" + shipment.getReceiptNumber());
                receiptLabel.setTextFill(Paint.valueOf("#333333"));
                receiptLabel.setFont(Font.font("System", FontWeight.BOLD, 12));

                Label destinationLabel = new Label(shipment.getDestination());
                destinationLabel.setTextFill(Paint.valueOf("#666666"));
                destinationLabel.setFont(Font.font("System", 10));

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
                String formattedDate = shipment.getCreateDate().format(formatter);
                Label createdDateLabel = new Label("created at: " + formattedDate);
                createdDateLabel.setTextFill(Paint.valueOf("#666666"));
                createdDateLabel.setFont(Font.font("System", 10));

                shipmentBox.getChildren().addAll(receiptLabel, destinationLabel, createdDateLabel);
                recentShipmentList.getChildren().add(shipmentBox);
            }
            System.out.println("DEBUG: Load Recent Shipment it's done!");
        } catch (IOException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private void setupMenuHoverEffects() {
        // Add hover effects to menu items
        addMenuHoverEffect(shipmentMenuItem);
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

    public void updateStatistics() {
        totalShipmentLabel.setText(String.valueOf(totalShipments));
        totalCourierLabel.setText(String.valueOf(totalCouriers));
        totalParcelLabel.setText(String.valueOf(totalParcels));
    }

    public void setTotalShipments(int count) {
        this.totalShipments = count;
        totalShipmentLabel.setText(String.valueOf(count));
    }

    public void setTotalCouriers(int count) {
        this.totalCouriers = count;
        totalCourierLabel.setText(String.valueOf(count));
    }

    public void setTotalParcels(int count) {
        this.totalParcels = count;
        totalParcelLabel.setText(String.valueOf(count));
    }

    public void refreshData() {
        // Update data, ntar sesuaikan sama database
        updateStatistics();
        loadRecentShipments();
    }

    public void cleanup() {
        if (clockTimeline != null) {
            clockTimeline.stop();
        }
    }

    @FXML
    private void handleOverviewClick(MouseEvent event) {
        System.out.println("Overview clicked");
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        System.out.println("Shipment clicked - Navigating to shipment page");
        navigateToPage(event, "shipment.fxml");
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

            cleanup();
            System.out.println("Successfully navigated to profile page");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman profile: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleCourierClick(MouseEvent event) {
        System.out.println("Courier clicked - Navigating to courier page");
        navigateToPage(event, "courier.fxml");
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        System.out.println("Parcel clicked");
        navigateToPage(event, "parcel.fxml");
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
                auth.logout();
                if (!SessionManager.getInstance().isLoggedIn()){
                    navigateToPage(event, "login.fxml");
                }
                //System.exit(0);
            }
        });
    }
}