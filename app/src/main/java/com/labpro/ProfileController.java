package com.labpro;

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
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class ProfileController implements Initializable {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<String> genderComboBox;

    @FXML
    private DatePicker birthDatePicker;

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
    private HBox overviewMenuItem;

    @FXML
    private HBox shipmentMenuItem;

    @FXML
    private HBox courierMenuItem;

    @FXML
    private HBox parcelMenuItem;

    @FXML
    private HBox profileMenuItem;

    @FXML
    private HBox settingsMenuItem;

    @FXML
    private HBox logoutMenuItem;

    // Sample user data - in real app, this would come from database
    private String currentUsername = "Lorem Ipsum";
    private String currentName = "";
    private String currentGender = "Lorem Ipsum";
    private LocalDate currentBirthDate = null;
    private String currentProfileImagePath = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupGenderComboBox();
        loadUserData();
        setupProfileImage();
        setupMenuHoverEffects();
    }

    private void setupMenuHoverEffects() {
        // Add hover effects to menu items
        addMenuHoverEffect(overviewMenuItem);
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

    private void setupGenderComboBox() {
        ObservableList<String> genderOptions = FXCollections.observableArrayList(
                "Male", "Female"
        );
        genderComboBox.setItems(genderOptions);
    }

    private void loadUserData() {
        // Load current user data into form fields
        usernameField.setText(currentUsername);
        nameField.setText(currentName);

        if (currentGender != null && !currentGender.equals("Lorem Ipsum")) {
            genderComboBox.setValue(currentGender);
        }

        if (currentBirthDate != null) {
            birthDatePicker.setValue(currentBirthDate);
        }
    }

    private void setupProfileImage() {
        // Set default profile image or load existing one
        if (currentProfileImagePath != null) {
            try {
                Image image = new Image("file:" + currentProfileImagePath);
                profileImageView.setImage(image);
            } catch (Exception e) {
                setDefaultProfileImage();
            }
        } else {
            setDefaultProfileImage();
        }
    }

    private void setDefaultProfileImage() {
        // You can set a default profile image here
        // For now, we'll leave it empty with the circle background
        profileImageView.setImage(null);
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
                profileImageView.setImage(image);
                currentProfileImagePath = file.getAbsolutePath();
            } catch (Exception e) {
                showAlert("Error", "Failed to load the selected image.", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleSaveChanges(ActionEvent event) {
        // Validate form data
        if (validateForm()) {
            // Save the changes
            currentUsername = usernameField.getText().trim();
            currentName = nameField.getText().trim();
            currentGender = genderComboBox.getValue();
            currentBirthDate = birthDatePicker.getValue();

            // In a real application, you would save this data to a database
            saveUserData();

            showAlert("Success", "Profile updated successfully!", Alert.AlertType.INFORMATION);
            navigateToOverview(event);
        }
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        // Validate username
        if (usernameField.getText() == null || usernameField.getText().trim().isEmpty()) {
            errors.append("Username is required.\n");
        }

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
        System.out.println("Username: " + currentUsername);
        System.out.println("Name: " + currentName);
        System.out.println("Gender: " + currentGender);
        System.out.println("Birth Date: " + currentBirthDate);
        System.out.println("Profile Image Path: " + currentProfileImagePath);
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

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Navigation handlers
    @FXML
    private void handleOverviewClick(MouseEvent event) {
        System.out.println("Navigate to Overview");
        navigateToOverview(event);
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        System.out.println("Navigate to Shipment");
        navigateToShipment(event);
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
    private void handleProfileClick() {
        System.out.println("Already on Profile page");
    }

    @FXML
    private void handleSettingsClick() {
        System.out.println("Navigate to Settings");
        // Add navigation logic here
    }

    @FXML
    private void handleLogoutClick() {
        handleLogout(null);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        // Show confirmation dialog
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout Confirmation");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("You will be redirected to the login screen.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Perform logout logic
                performLogout();
            }
        });
    }

    private void performLogout() {
        // Clear user session data
        currentUsername = null;
        currentName = null;
        currentGender = null;
        currentBirthDate = null;
        currentProfileImagePath = null;

        // In a real application, you would:
        // 1. Clear authentication tokens
        // 2. Navigate to login screen
        // 3. Close current session

        System.out.println("User logged out successfully");

        // Example: Close the application or navigate to login
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Getter methods for accessing current user data
    public String getCurrentUsername() {
        return currentUsername;
    }

    public String getCurrentName() {
        return currentName;
    }

    public String getCurrentGender() {
        return currentGender;
    }

    public LocalDate getCurrentBirthDate() {
        return currentBirthDate;
    }

    public String getCurrentProfileImagePath() {
        return currentProfileImagePath;
    }

    // Setter methods for initializing user data from external sources
    public void setCurrentUsername(String username) {
        this.currentUsername = username;
        if (usernameField != null) {
            usernameField.setText(username);
        }
    }

    public void setCurrentName(String name) {
        this.currentName = name;
        if (nameField != null) {
            nameField.setText(name);
        }
    }

    public void setCurrentGender(String gender) {
        this.currentGender = gender;
        if (genderComboBox != null) {
            genderComboBox.setValue(gender);
        }
    }

    public void setCurrentBirthDate(LocalDate birthDate) {
        this.currentBirthDate = birthDate;
        if (birthDatePicker != null) {
            birthDatePicker.setValue(birthDate);
        }
    }

    public void setCurrentProfileImagePath(String imagePath) {
        this.currentProfileImagePath = imagePath;
        setupProfileImage();
    }
}