package com.labpro;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import com.labpro.plugin.PluginLoader;
import com.labpro.service.Authentication;
import com.labpro.service.RepositoryManager;
import com.labpro.service.SessionManager;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

 public class SettingsController implements Initializable {

    // FXML Components
    @FXML private ScrollPane mainScrollPane;
    @FXML private Circle userAvatar;

    private Authentication auth = new Authentication();
    private String currentPath;
    private File selectedDirectory;

    // Settings Components
    @FXML private TextField fileStorageField;
    @FXML private Button browseBtn;
    @FXML private ComboBox<String> fileFormatComboBox;
    @FXML private Button loadPluginBtn;
    @FXML private Button removePluginBtn;
    @FXML private Button saveBtn;
    @FXML private ComboBox<String> activePluginComboBox;

    // Menu Items
    @FXML private HBox overviewMenuItem;
    @FXML private HBox shipmentMenuItem;
    @FXML private HBox courierMenuItem;
    @FXML private HBox parcelMenuItem;
    @FXML private HBox settingsMenuItem;
    @FXML private HBox logoutMenuItem;

    private String selectedPlugin = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize file format options
        initializeFileFormats();
        // Setup hover effects for menu items
        setupMenuHoverEffects();
        handleActivePluginDropDown();
    }

    private void initializeFileFormats() {
        fileFormatComboBox.getItems().addAll(
                "JSON (.json)",
                "XML (.xml)"
        );
    }

    private void handleActivePluginDropDown() {
        activePluginComboBox.getItems().removeAll();
        activePluginComboBox.getItems().addAll(PluginLoader.getPluginPaths());
        activePluginComboBox.setOnAction(e -> {
            selectedPlugin = activePluginComboBox.getValue();
        });
    }

    private void setupMenuHoverEffects() {
        setupMenuItemHover(overviewMenuItem);
        setupMenuItemHover(shipmentMenuItem);
        setupMenuItemHover(courierMenuItem);
        setupMenuItemHover(parcelMenuItem);
        setupMenuItemHover(logoutMenuItem);
    }

    private void setupMenuItemHover(HBox menuItem) {
        menuItem.setOnMouseEntered(e -> {
            if (!menuItem.equals(settingsMenuItem)) { // Don't apply hover to active item
                menuItem.setStyle(menuItem.getStyle() + "; -fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 8;");
            }
        });

        menuItem.setOnMouseExited(e -> {
            if (!menuItem.equals(settingsMenuItem)) { // Don't remove style from active item
                String currentStyle = menuItem.getStyle();
                menuItem.setStyle(currentStyle.replace("; -fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 8;", ""));
            }
        });
    }

    // Settings Action Handlers
    @FXML
    private void handleBrowse() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Storage Directory");

        // Set initial directory if the current path exists
        currentPath = fileStorageField.getText();
        if (currentPath != null && !currentPath.isEmpty()) {
            File currentDir = new File(currentPath);
            if (currentDir.exists() && currentDir.isDirectory()) {
                directoryChooser.setInitialDirectory(currentDir.getParentFile());
            }
        }

        Stage stage = (Stage) browseBtn.getScene().getWindow();
        selectedDirectory = directoryChooser.showDialog(stage);
        currentPath = selectedDirectory.getAbsolutePath();

        if (selectedDirectory != null) {
            fileStorageField.setText(selectedDirectory.getAbsolutePath());
            showSuccessAlert("Directory Updated", "Storage directory has been updated successfully.");
        }
    }

    @FXML
    private void handleLoadPlugin() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Plugin File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("JAR Files", "*.jar"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        Stage stage = (Stage) loadPluginBtn.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            PluginLoader.loadNewPlugin(selectedFile.getAbsolutePath());
            showSuccessAlert("Plugin Loaded", "Plugin '" + selectedFile.getName() + " at " + selectedFile.getAbsolutePath() + " has been loaded successfully.");
        }
        handleActivePluginDropDown();
    }

    @FXML
    private void handleRemovePlugin() {
        if (selectedPlugin != null) {
            System.out.println("Delete plugin: " + selectedPlugin);
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Remove Plugin");
            alert.setHeaderText("Remove Plugin Confirmation");
            alert.setContentText("Are you sure you want to remove plugin " + selectedPlugin + "?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
//                ParcelRepository parcelRepo = new ParcelRepository();
                    try {
                        PluginLoader.removePlugin(selectedPlugin);
                    } catch (RuntimeException e) {
                        showError("Delete Shipment Exception", "Error deleting shipment");
                    }

                    System.out.println("Plugin removed: " + selectedPlugin);
                }
            });
            selectedPlugin = null;

        }

    }

    @FXML
    private void handleSaveChanges(){
        if (selectedDirectory == null) {
            showError("No Directory Selected", "Please select a directory before saving changes.");
            return;
        }

        String newPath = selectedDirectory.getAbsolutePath();
        fileStorageField.setText(newPath);

        String fmt = fileFormatComboBox.getValue();
        boolean isJson = fmt != null && fmt.startsWith("JSON"); 

        RepositoryManager.getInstance().setBaseFilePath(newPath);
        RepositoryManager.getInstance().setIsJson(isJson);

        showSuccessAlert("Directory Saved", "All repository file paths have been updated to:\n" + newPath);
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

            System.out.println("Successfully navigated to page");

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

    // Navigation Handlers
    @FXML
    private void handleOverviewClick(MouseEvent event) {
        navigateToPage(event, "overview.fxml");
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        navigateToPage(event, "shipment.fxml");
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
    private void handleSettingsClick() {
        // Already on settings page, do nothing or refresh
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

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showConfirmationAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Getters for accessing components (if needed by other classes)
    public TextField getFileStorageField() {
        return fileStorageField;
    }

    public ComboBox<String> getFileFormatComboBox() {
        return fileFormatComboBox;
    }
}