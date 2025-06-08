package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import com.labpro.service.Authentication;
import com.labpro.service.SessionManager;
import com.labpro.model.Courier;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CourierSidebarController implements Initializable {

    @FXML private HBox dashboardMenuItem;
    @FXML private HBox profileMenuItem;
    @FXML private HBox logoutMenuItem;
    @FXML private ImageView userAvatarView;

    private Authentication auth = new Authentication();
    private Courier currentCourier = SessionManager.getInstance().getCurrentUser().getCourier();

    // Enum untuk menentukan halaman aktif
    public enum ActivePage {
        DASHBOARD("dashboard"),
        PROFILE("profile");

        private final String pageName;

        ActivePage(String pageName) {
            this.pageName = pageName;
        }

        public String getPageName() {
            return pageName;
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupMenuHoverEffects();
        loadUserAvatar();
    }

    private void loadUserAvatar() {
        try {
            String photoPath = currentCourier.getPhoto();
            Image avatar = new Image("file:" + photoPath);
            userAvatarView.setImage(avatar);

            // Apply circular clipping
            Circle clip = new Circle(20, 20, 20);
            userAvatarView.setClip(clip);
        } catch (Exception e) {
            // Set default avatar if loading fails
            System.out.println("Failed to load user avatar: " + e.getMessage());
        }
    }

    private void setupMenuHoverEffects() {
        addMenuHoverEffect(dashboardMenuItem);
        addMenuHoverEffect(profileMenuItem);
        addMenuHoverEffect(logoutMenuItem);
    }

    private void addMenuHoverEffect(HBox menuItem) {
        if (menuItem == null) return;

        menuItem.setOnMouseEntered(e -> {
            if (!isMenuItemActive(menuItem)) {
                menuItem.setStyle(menuItem.getStyle() + "; -fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 8;");
            }
        });

        menuItem.setOnMouseExited(e -> {
            if (!isMenuItemActive(menuItem)) {
                String style = menuItem.getStyle();
                if (style.contains("; -fx-background-color: rgba(255,255,255,0.05)")) {
                    style = style.replace("; -fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 8;", "");
                    menuItem.setStyle(style);
                }
            }
        });
    }

    private boolean isMenuItemActive(HBox menuItem) {
        return menuItem.getStyle().contains("rgba(255,255,255,0.1)");
    }

    // Method untuk set active menu dari controller parent
    public void setActiveMenu(ActivePage activePage) {
        // Reset semua menu ke state tidak aktif
        resetAllMenus();

        // Set menu yang aktif
        switch (activePage) {
            case DASHBOARD:
                setMenuActive(dashboardMenuItem);
                break;
            case PROFILE:
                setMenuActive(profileMenuItem);
                break;
        }
    }

    private void resetAllMenus() {
        setMenuInactive(dashboardMenuItem);
        setMenuInactive(profileMenuItem);
    }

    private void setMenuActive(HBox menuItem) {
        if (menuItem == null) return;

        menuItem.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 8; -fx-padding: 12 15;");

        // Set text color to white for active menu
        menuItem.getChildren().forEach(node -> {
            if (node instanceof Label) {
                ((Label) node).setTextFill(javafx.scene.paint.Color.WHITE);
            }
        });
    }

    private void setMenuInactive(HBox menuItem) {
        if (menuItem == null) return;

        menuItem.setStyle("-fx-padding: 12 15;");

        // Set text color to #A8B3FF for inactive menu
        menuItem.getChildren().forEach(node -> {
            if (node instanceof Label) {
                ((Label) node).setTextFill(javafx.scene.paint.Color.web("#A8B3FF"));
            }
        });
    }

    // Navigation handlers
    @FXML
    private void handleDashboardClick(MouseEvent event) {
        navigateToPage(event, "dashboard.fxml");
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
                if (!SessionManager.getInstance().isLoggedIn()) {
                    navigateToPage(event, "login.fxml");
                }
            }
        });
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
            showError("Navigation Error", "Gagal memuat halaman: " + e.getMessage());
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
}