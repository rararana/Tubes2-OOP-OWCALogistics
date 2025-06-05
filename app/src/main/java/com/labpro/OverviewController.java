package com.labpro;

import com.labpro.model.Courier;
import com.labpro.model.Parcel;
import com.labpro.model.Shipment;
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
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class OverviewController implements Initializable {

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

    private Authentication auth = new Authentication();
    // Data properties
    private int totalShipments;
    private int totalCouriers;
    private int totalParcels;
    private Timeline clockTimeline;

    ShipmentRepository shipmentRepo;
    CourierRepository courierRepo;
    ParcelRepository parcelRepo;

    // Sample data for recent shipments
    private ObservableList<Shipment> recentShipments;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();
        courierRepo = RepositoryManager.getInstance().getCourierRepository();
        parcelRepo = RepositoryManager.getInstance().getParcelRepository();
        initializeData();

        // Set up real-time clock
        setupClock();

        // Load recent shipments
        loadRecentShipments();

        // Set up menu hover effects
        setupMenuHoverEffects();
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
            ShipmentRepository shipmentRepo = new ShipmentRepository();
            recentShipments = shipmentRepo.findAll();

            // Update recent shipment list UI would be handled here
            // The FXML already contains the static list items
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