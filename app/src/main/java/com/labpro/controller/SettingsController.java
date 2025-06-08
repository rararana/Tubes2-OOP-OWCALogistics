package com.labpro.controller;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

import com.labpro.plugin.PluginLoader;
import com.labpro.service.Authentication;
import com.labpro.service.RepositoryManager;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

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

    @FXML private AdminSidebarController sidebarController;

    private String selectedPlugin = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize file format options
        initializeFileFormats();
        // Setup hover effects for menu items
        setupMenuHoverEffects();
        handleActivePluginDropDown();

        if (sidebarController != null) {
            sidebarController.setActiveMenu(AdminSidebarController.ActivePage.SETTINGS);
        }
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
         // Add hover effects to menu items
         addMenuHoverEffect(overviewMenuItem);
         addMenuHoverEffect(shipmentMenuItem);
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

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}