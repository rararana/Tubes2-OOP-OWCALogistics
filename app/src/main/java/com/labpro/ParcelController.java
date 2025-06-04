package com.labpro;

import com.labpro.model.Parcel;
import com.labpro.repository.ParcelRepository;
import javafx.animation.FadeTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ResourceBundle;

// --- START: NEW IMPORTS FOR BARCODE SCANNER (JavaFX & JavaCV) ---
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.javacv.OpenCVFrameGrabber;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.global.opencv_imgproc;

import javafx.scene.image.WritableImage;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritablePixelFormat;

import java.nio.ByteBuffer;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.io.ByteArrayInputStream;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.ChecksumException;
import com.google.zxing.FormatException;
import com.google.zxing.NotFoundException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.Result;
import com.google.zxing.DecodeHintType;
import com.google.zxing.BarcodeFormat;

import javafx.application.Platform;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Modality;

import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.HashMap;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ParcelController implements Initializable {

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

    @FXML
    private Button avatarBtn;
    @FXML
    private Button addBtn;
    @FXML
    private Button prevBtn;
    @FXML
    private Button nextBtn;

    @FXML
    private TableView<Parcel> parcelTable;
    @FXML
    private TableColumn<Parcel, String> idColumn;
    @FXML
    private TableColumn<Parcel, String> dimensionColumn;
    @FXML
    private TableColumn<Parcel, String> weightColumn;
    @FXML
    private TableColumn<Parcel, String> typeColumn;
    @FXML
    private TableColumn<Parcel, Void> actionsColumn;

    @FXML
    private Label pageLabel;

    private ObservableList<Parcel> parcelData;
    private List<Parcel> allParcels; // Store all parcel data
    private int currentPage = 1;
    private int totalPages = 1;
    private final int itemsPerPage = 10;

    private final Map<String, String> barcodeTypeMap = new HashMap<>(Map.of( // Ubah EnumMap jadi HashMap
        "ele", "electronics",
        "fas", "fashion",
        "boo", "books",
        "foo", "food",
        "doc", "document",
        "med", "medicine",
        "oth", "other"
    ));

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        loadData();
        updatePagination();
        loadCurrentPageData();
        setupMenuHoverEffects();
    }

    private void setupMenuHoverEffects() {
        // Add hover effects to menu items
        addMenuHoverEffect(overviewMenuItem);
        addMenuHoverEffect(shipmentMenuItem);
        addMenuHoverEffect(courierMenuItem);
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

    private void setupTable() {
        // Disable table scrolling
        parcelTable.setRowFactory(tv -> {
            TableRow<Parcel> row = new TableRow<>();
            return row;
        });

        // Set table policy to disable scrollbars
        parcelTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Setup columns - PERBAIKAN: Sesuaikan dengan nama property di model
        idColumn.setCellValueFactory(new PropertyValueFactory<>("iD"));
        dimensionColumn.setCellValueFactory(cellData -> {
            Map<String, Double> dim = cellData.getValue().getDimension();
            if (dim != null) {
                String dimensionStr = String.format("%.1f x %.1f x %.1f cm",
                        dim.get("length"), dim.get("width"), dim.get("height"));
                return new SimpleStringProperty(dimensionStr);
            }
            return new SimpleStringProperty("N/A");
        });

        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        // Setup Actions column with Edit and Delete buttons
        actionsColumn.setCellFactory(new Callback<TableColumn<Parcel, Void>, TableCell<Parcel, Void>>() {
            @Override
            public TableCell<Parcel, Void> call(TableColumn<Parcel, Void> param) {
                return new TableCell<Parcel, Void>() {
                    private final Button editBtn = new Button();
                    private final Button deleteBtn = new Button();
                    private final HBox actionBox = new HBox(10);

                    {
                        // Setup Edit button
                        editBtn.setText("✏");
                        editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; -fx-font-size: 16;");
                        editBtn.setOnAction(event -> {
                            Parcel parcel = getTableView().getItems().get(getIndex());
                            handleEditParcel(parcel);
                        });

                        // Setup Delete button
                        deleteBtn.setText("🗑");
                        deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; -fx-font-size: 16;");
                        deleteBtn.setOnAction(event -> {
                            Parcel parcel = getTableView().getItems().get(getIndex());
                            handleDeleteParcel(parcel);
                        });

                        actionBox.getChildren().addAll(editBtn, deleteBtn);
                        actionBox.setAlignment(Pos.CENTER);
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(actionBox);
                        }
                    }
                };
            }
        });
        
        parcelData = FXCollections.observableArrayList();
        parcelTable.setItems(parcelData);
    }

    private void loadData() {
        try {
            ParcelRepository parcelRepo = new ParcelRepository();
            ObservableList<com.labpro.model.Parcel> repoParcels = parcelRepo.findAll();

            allParcels = new ArrayList<>();

            for (com.labpro.model.Parcel repoParcel : repoParcels) {
                allParcels.add(repoParcel);
            }
            System.out.println("Loaded " + allParcels.size() + " parcels");

            calculateTotalPages();
            loadCurrentPageData();

        } catch (IOException exception) {
            System.err.println("Error loading parcel data: " + exception.getMessage());
            exception.printStackTrace();
            allParcels = new ArrayList<>();
            parcelData = FXCollections.observableArrayList();
            parcelTable.setItems(parcelData);
        }
    }

    private void calculateTotalPages() {
        totalPages = (int) Math.ceil((double) allParcels.size() / itemsPerPage);
        if (totalPages == 0) totalPages = 1;
    }

    private void loadCurrentPageData() {
        parcelData.clear();

        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, allParcels.size());

        for (int i = startIndex; i < endIndex; i++) {
            parcelData.add(allParcels.get(i));
        }

        parcelTable.refresh();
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

            System.out.println("Successfully navigated to page");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Unexpected Error", "Terjadi kesalahan yang tidak terduga: " + e.getMessage());
        }
    }

    // Navigation handlers
    @FXML
    private void handleOverviewClick(MouseEvent event) {
        System.out.println("Overview clicked");
        navigateToPage(event, "overview.fxml");
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        System.out.println("Shipment clicked");
        navigateToPage(event, "shipment.fxml");
    }

    @FXML
    private void handleCourierClick(MouseEvent event) {
        System.out.println("Courier clicked");
        navigateToPage(event, "courier.fxml");
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        System.out.println("Parcel clicked");
        // Already on Parcel page
    }

    @FXML
    private void handleProfileClick(MouseEvent event) {
        System.out.println("Profile clicked");
        navigateToPage(event, "profile.fxml");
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
                System.out.println("User logged out");
                navigateToPage(event, "login.fxml");
                //System.exit(0);
            }
        });
    }

    // Action handlers
    @FXML
    private void handleAddNewParcel() {
        System.out.println("Add New Parcel clicked");
        showAddParcelDialog();
    }

    private void handleEditParcel(Parcel parcel) {
        System.out.println("Edit parcel: " + parcel.getID());
        showEditParcelDialog(parcel);
    }

    private void handleDeleteParcel(Parcel parcel) {
        System.out.println("Delete parcel: " + parcel.getID());
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Parcel");
        alert.setHeaderText("Delete Parcel Confirmation");
        alert.setContentText("Are you sure you want to delete parcel " + parcel.getID() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                ParcelRepository parcelRepo = new ParcelRepository();
                try {
                    parcelRepo.delete(parcel.getID());
                } catch (IOException e) {
                    showError("Delete Parcel Exception", "Error deleting parcel");
                }
                calculateTotalPages();

                // Adjust current page if necessary
                if (currentPage > totalPages && totalPages > 0) {
                    currentPage = totalPages;
                }

                updatePagination();
                //loadCurrentPageData();
                System.out.println("Parcel deleted: " + parcel.getID());
                loadData();
            }
        });
    }

    // Pagination handlers
    @FXML
    private void handlePrevious() {
        if (currentPage > 1) {
            currentPage--;
            updatePagination();
            loadCurrentPageData();
            System.out.println("Previous page: " + currentPage);
        }
    }

    @FXML
    private void handleNext() {
        if (currentPage < totalPages) {
            currentPage++;
            updatePagination();
            loadCurrentPageData();
            System.out.println("Next page: " + currentPage);
        }
    }

    private void updatePagination() {
        pageLabel.setText(currentPage + " of " + totalPages);
        prevBtn.setDisable(currentPage <= 1);
        nextBtn.setDisable(currentPage >= totalPages);
    }

    private void showAddParcelDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Parcel");
        dialog.setHeaderText(null);

        dialog.getDialogPane().setStyle(
                "-fx-background-color: #B8D4F0;" +
                        "-fx-padding: 20px;" +
                        "-fx-font-family: 'System';"
        );

        Label inputByBarcodeLabel = new Label("Input by barcode");
        inputByBarcodeLabel.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-text-fill: #333333;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0 0 5px 0;"
        );

        // Barcode Icon Button
        Button barcodeIconButton = new Button();
        try {
            // Load the barcode icon image
            Image barcodeIcon = new Image(getClass().getResourceAsStream("/assets/barcode_icon.jpg"));
            ImageView barcodeImageView = new ImageView(barcodeIcon);
            barcodeImageView.setFitWidth(40);
            barcodeImageView.setFitHeight(24);
            barcodeIconButton.setGraphic(barcodeImageView);
        } catch (NullPointerException e) {
            System.err.println("Barcode icon not found. Make sure the path is correct.");
            barcodeIconButton.setText("Barcode");
        }

        barcodeIconButton.setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 8px;"
        );

        // HBox to combine the label and the barcode icon button
        HBox barcodeInputLayout = new HBox(5);
        barcodeInputLayout.setAlignment(Pos.CENTER_LEFT);
        barcodeInputLayout.getChildren().addAll(inputByBarcodeLabel, barcodeIconButton);

        // Create form fields with proper styling
        TextField lengthField = new TextField();
        lengthField.setPromptText("Length");
        lengthField.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        TextField widthField = new TextField();
        widthField.setPromptText("Width");
        widthField.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        TextField heightField = new TextField();
        heightField.setPromptText("Height");
        heightField.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        TextField weightField = new TextField();
        weightField.setPromptText("XXX");
        weightField.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("electronics", "fashion", "books", "food", "document", "medicine", "other");
        typeComboBox.setPromptText("Type");
        typeComboBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        // Create labels with proper styling
        Label dimensionLabel = new Label("Dimension (cm)");
        dimensionLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-padding: 0 0 8px 0;"
        );

        Label weightLabel = new Label("Weight (g)");
        weightLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-padding: 15px 0 8px 0;"
        );

        Label typeLabel = new Label("Type");
        typeLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-padding: 15px 0 8px 0;"
        );

        // Create form layout
        VBox formLayout = new VBox();
        formLayout.setSpacing(8);
        formLayout.getChildren().addAll(
                barcodeInputLayout,
                dimensionLabel,
                lengthField,
                widthField,
                heightField,
                weightLabel,
                weightField,
                typeLabel,
                typeComboBox
        );
        formLayout.setPadding(new Insets(20, 20, 60, 20)); // Extra bottom padding for buttons

        dialog.getDialogPane().setContent(formLayout);

        // Create custom buttons
        ButtonType saveButtonType = new ButtonType("SAVE", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("CANCEL", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().addAll(cancelButtonType, saveButtonType);

        // Style the buttons
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-pref-width: 100px;" +
                        "-fx-pref-height: 40px;" +
                        "-fx-cursor: hand;"
        );

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(cancelButtonType);
        cancelButton.setStyle(
                "-fx-background-color: #F44336;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-pref-width: 100px;" +
                        "-fx-pref-height: 40px;" +
                        "-fx-cursor: hand;"
        );

        // Position buttons at the bottom
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(saveButton, cancelButton);
        buttonBox.setPadding(new Insets(20, 0, 0, 0));

        // Add close button (X) functionality
        dialog.setOnCloseRequest(e -> dialog.close());

        dialog.showAndWait().ifPresent(response -> {
            if (response == saveButtonType) {
                String lengthStr = lengthField.getText();
                String widthStr = widthField.getText();
                String heightStr = heightField.getText();
                String weightStr = weightField.getText();
                String type = typeComboBox.getValue();

                if (lengthStr != null && !lengthStr.trim().isEmpty() &&
                        widthStr != null && !widthStr.trim().isEmpty() &&
                        heightStr != null && !heightStr.trim().isEmpty() &&
                        weightStr != null && !weightStr.trim().isEmpty() &&
                        type != null) {

                    try {
                        double length = Double.parseDouble(lengthStr);
                        double width = Double.parseDouble(widthStr);
                        double height = Double.parseDouble(heightStr);
                        double weight = Double.parseDouble(weightStr);

                        ParcelRepository parcelRepo = new ParcelRepository();
                        Parcel newParcel = new Parcel(length, width, height, weight, type);
                        parcelRepo.addItem(newParcel);

                        calculateTotalPages();
                        updatePagination();
                        loadCurrentPageData();

                        System.out.println("New parcel added: L=" + length + ", W=" + width + ", H=" + height + ", Weight=" + weight + ", Type=" + type);
                    } catch (NumberFormatException e) {
                        // Show error dialog for invalid number format
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Invalid Input");
                        alert.setHeaderText("Please enter valid numbers for dimensions and weight");
                        alert.showAndWait();
                    } catch (Exception e) {
                        showError("Add Parcel Exception", "Something wrong happens when adding the parcel");
                    }
                } else {
                    // Show error dialog for empty fields
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Incomplete Information");
                    alert.setHeaderText("Please fill in all fields");
                    alert.showAndWait();
                }
                loadData();
            }
        });
    }

    private void showEditParcelDialog(Parcel existingParcel) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Parcel");
        dialog.setHeaderText(null); // Remove header text to match design

        // Set dialog pane style to match the blue background
        dialog.getDialogPane().setStyle(
                "-fx-background-color: #B8D4F0;" +
                        "-fx-padding: 20px;" +
                        "-fx-font-family: 'System';"
        );

        // Create form fields with proper styling and pre-filled values
        TextField lengthField = new TextField();
        lengthField.setText(String.valueOf(existingParcel.getDimension().get("length")));
        lengthField.setPromptText("Length");
        lengthField.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        TextField widthField = new TextField();
        widthField.setText(String.valueOf(existingParcel.getDimension().get("width")));
        widthField.setPromptText("Width");
        widthField.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        TextField heightField = new TextField();
        heightField.setText(String.valueOf(existingParcel.getDimension().get("height")));
        heightField.setPromptText("Height");
        heightField.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        TextField weightField = new TextField();
        weightField.setText(String.valueOf(existingParcel.getWeight()));
        weightField.setPromptText("Weight");
        weightField.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("electronics", "fashion", "books", "food", "document", "medicine", "other");
        typeComboBox.setValue(existingParcel.getType()); // Set current value
        typeComboBox.setPromptText("Type");
        typeComboBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 12px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-pref-height: 45px;"
        );

        // Create labels with proper styling
        Label dimensionLabel = new Label("Dimension (cm)");
        dimensionLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-padding: 0 0 8px 0;"
        );

        Label weightLabel = new Label("Weight (g)");
        weightLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-padding: 15px 0 8px 0;"
        );

        Label typeLabel = new Label("Type");
        typeLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-padding: 15px 0 8px 0;"
        );

        // Create form layout
        VBox formLayout = new VBox();
        formLayout.setSpacing(8);
        formLayout.getChildren().addAll(
                dimensionLabel,
                lengthField,
                widthField,
                heightField,
                weightLabel,
                weightField,
                typeLabel,
                typeComboBox
        );
        formLayout.setPadding(new Insets(20, 20, 60, 20)); // Extra bottom padding for buttons

        dialog.getDialogPane().setContent(formLayout);

        // Create custom buttons
        ButtonType saveButtonType = new ButtonType("SAVE", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("CANCEL", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        // Style the buttons
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-pref-width: 100px;" +
                        "-fx-pref-height: 40px;" +
                        "-fx-cursor: hand;"
        );

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(cancelButtonType);
        cancelButton.setStyle(
                "-fx-background-color: #F44336;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-pref-width: 100px;" +
                        "-fx-pref-height: 40px;" +
                        "-fx-cursor: hand;"
        );

        // Position buttons at the bottom
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(saveButton, cancelButton);
        buttonBox.setPadding(new Insets(20, 0, 0, 0));

        // Add close button (X) functionality
        dialog.setOnCloseRequest(e -> dialog.close());

        dialog.showAndWait().ifPresent(response -> {
            if (response == saveButtonType) {
                ParcelRepository parcelRepo = new ParcelRepository();

                String lengthStr = lengthField.getText();
                String widthStr = widthField.getText();
                String heightStr = heightField.getText();
                String weightStr = weightField.getText();
                String type = typeComboBox.getValue();

                if (lengthStr != null && !lengthStr.trim().isEmpty() &&
                        widthStr != null && !widthStr.trim().isEmpty() &&
                        heightStr != null && !heightStr.trim().isEmpty() &&
                        weightStr != null && !weightStr.trim().isEmpty() &&
                        type != null) {

                    try {
                        double length = Double.parseDouble(lengthStr);
                        double width = Double.parseDouble(widthStr);
                        double height = Double.parseDouble(heightStr);
                        double weight = Double.parseDouble(weightStr);

                        // Update existing parcel data
                        existingParcel.setLength(length);
                        existingParcel.setWidth(width);
                        existingParcel.setHeight(height);
                        existingParcel.setWeight(weight);
                        existingParcel.setType(type);

                        parcelRepo.update(existingParcel);

                        // Refresh the UI
                        calculateTotalPages();
                        updatePagination();
                        loadCurrentPageData();

                        System.out.println("Parcel updated: ID=" + existingParcel.getID() +
                                ", L=" + length + ", W=" + width + ", H=" + height +
                                ", Weight=" + weight + ", Type=" + type);
                    } catch (NumberFormatException e) {
                        // Show error dialog for invalid number format
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Invalid Input");
                        alert.setHeaderText("Please enter valid numbers for dimensions and weight");
                        alert.showAndWait();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    // Show error dialog for empty fields
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Incomplete Information");
                    alert.setHeaderText("Please fill in all fields");
                    alert.showAndWait();
                }
            }
        });
    }

    // Alternative method if you need to pass parcel by ID
    private void showEditParcelDialog(int parcelId) {
        // Find the parcel by ID from your collection
        Parcel existingParcel = allParcels.stream()
                .filter(p -> p.getID().equals(parcelId))
                .findFirst()
                .orElse(null);

        if (existingParcel != null) {
            showEditParcelDialog(existingParcel);
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Parcel not found");
            alert.showAndWait();
        }
    }
}