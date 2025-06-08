package com.labpro.controller;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

import com.labpro.enums.Gender;
import com.labpro.model.Courier;
import com.labpro.service.Authentication;
import com.labpro.service.CourierManager;
import com.labpro.service.SessionManager;

import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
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
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ProfileController implements Initializable {

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<Gender> genderComboBox;

    @FXML
    private DatePicker birthDatePicker;

    @FXML
    private Label usernameField;

    @FXML
    private ImageView profileImageView;

    @FXML
    private Button changePhotoBtn;

    @FXML
    private Button saveBtn;

    @FXML
    private Button avatarBtn;

    // Navigation menu items
    @FXML
    private HBox dashboardMenuItem;

    @FXML
    private HBox profileMenuItem;

    @FXML
    private HBox logoutMenuItem;

    @FXML private ImageView userAvatarView;
    @FXML private CourierSidebarController sidebarController;

    private Authentication auth = new Authentication();

    // Sample user data - in real app, this would come from database
    private Courier currentCourier = SessionManager.getInstance().getCurrentUser().getCourier();
    private CourierManager courierMgr = new CourierManager();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupGenderComboBox();
        loadUserData();
        setupProfileImage();
        setupMenuHoverEffects();
        setUsernameField();

        if (sidebarController != null) {
            sidebarController.setActiveMenu(CourierSidebarController.ActivePage.PROFILE);
        }
    }

    private void setUsernameField(){
        Courier currUser = SessionManager.getInstance().getCurrentUser().getCourier();
        usernameField.setText(currUser.getCourierName());
    }

    private void setupMenuHoverEffects() {
        // Add hover effects to menu items
        addMenuHoverEffect(dashboardMenuItem);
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

    private void setupGenderComboBox() {
        ObservableList<Gender> genderOptions = FXCollections.observableArrayList(
                Gender.Man, Gender.Woman
        );
        genderComboBox.setItems(genderOptions);
    }

    private void loadUserData() {
        // Load current user data into form fields
        nameField.setText(currentCourier.getCourierName());

        if (currentCourier.getGender() != null) {
            genderComboBox.setValue(currentCourier.getGender());
        }

        if (currentCourier.getBirthDate() != null) {
            birthDatePicker.setValue(currentCourier.getBirthDate());
        }
    }

    private void setupProfileImage() {
        // Set default profile image or load existing one
        if (currentCourier.getPhoto() != null && !currentCourier.getPhoto().isEmpty()) {
            System.out.println("Loading photo from: " + currentCourier.getPhoto());
            try {
                Image image = new Image("file:" + currentCourier.getPhoto());

                // Set image to both ImageViews
                profileImageView.setImage(image);

                // Set image to header avatar (small one)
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

    private void setDefaultProfileImage() {
        profileImageView.setImage(null);
        if (userAvatarView != null) {
            userAvatarView.setImage(null);
        }
    }

    @FXML
    private void handleChangePhoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Picture");

        // Set file extension filters
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
                "Image files (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg");
        fileChooser.getExtensionFilters().add(extFilter);

        // Show open file dialog
        Stage stage = (Stage) profileImageView.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            try {
                Image image = new Image(file.toURI().toString());

                // Set image to both ImageViews
                profileImageView.setImage(image);
                if (userAvatarView != null) {
                    userAvatarView.setImage(image);
                }

                // Update courier data
                Courier c = new Courier(currentCourier);
                c.setPhoto(file.getAbsolutePath());
                courierMgr.updateCourier(c);

                // Update current courier reference
                currentCourier = c;

            } catch (Exception e) {
                showAlert("Error", "Failed to load the selected image.", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleSaveChanges(ActionEvent event) throws IOException {
        // Validate form data
        if (validateForm()) {
            // Save the changes
            currentCourier.setCourierName(nameField.getText().trim());
            currentCourier.setGender(genderComboBox.getValue());
            currentCourier.setBirthDate(birthDatePicker.getValue());
            courierMgr.updateCourier(currentCourier);

            // In a real application, you would save this data to a database
            saveUserData();

            showAlert("Success", "Profile updated successfully!", Alert.AlertType.INFORMATION);
            navigateToOverview(event);
        }
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        // Validate name
        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            errors.append("Name is required.\n");
        }

        // Validate gender
        if (genderComboBox.getValue() == null) {
            errors.append("Please select a gender.\n");
        }

        // Validate birth date
        if (birthDatePicker.getValue() == null) {
            errors.append("Birth date is required.\n");
        } else if (birthDatePicker.getValue().isAfter(LocalDate.now())) {
            errors.append("Birth date cannot be in the future.\n");
        }

        if (errors.length() > 0) {
            showAlert("Validation Error", errors.toString(), Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }

    private void saveUserData() {
        // This method would typically interact with a database or API
        // For now, we'll just print the data to console
        System.out.println("Saving user data:");
        System.out.println("Name: " + currentCourier.getCourierName());
        System.out.println("Gender: " + currentCourier.getGender());
        System.out.println("Birth Date: " + currentCourier.getBirthDate());
        System.out.println("Profile Image Path: " + currentCourier.getPhoto());
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void navigateToOverview(ActionEvent event) {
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
        navigateToPage(event, "dashboard.fxml");
    }

    @FXML
    private void handleProfileClick() {
        System.out.println("Already on Profile page");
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

    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Getter methods for accessing current user data

    public LocalDate getCurrentBirthDate() {
        return currentCourier.getBirthDate();
    }

    public String getCurrentProfileImagePath() {
        return currentCourier.getPhoto();
    }

    // Setter methods for initializing user data from external sources

    public void setCurrentName() {
        if (nameField != null) {
            nameField.setText(currentCourier.getCourierName());
        }
    }

    public void setCurrentGender() {
        if (genderComboBox != null) {
            genderComboBox.setValue(currentCourier.getGender());
        }
    }

    public void setCurrentBirthDate() {
        if (birthDatePicker != null) {
            birthDatePicker.setValue(currentCourier.getBirthDate());
        }
    }

    public void setCurrentProfileImagePath() {
        setupProfileImage();
    }
}