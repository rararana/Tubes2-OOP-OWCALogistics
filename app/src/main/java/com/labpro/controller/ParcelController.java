package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import com.labpro.enums.ParcelStatus;
import com.labpro.model.Parcel;
import com.labpro.repository.ParcelRepository;
import com.labpro.service.Authentication;
import com.labpro.service.RepositoryManager;
import com.labpro.service.SessionManager;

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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;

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
    private AdminSidebarController sidebarController;

    @FXML
    private Label pageLabel;

    private Authentication auth = new Authentication();
    private ObservableList<Parcel> parcelData;
    private ParcelRepository parcelRepo;
    private List<Parcel> allParcels; // Store all parcel data
    private int currentPage = 1;
    private int totalPages = 1;
    private final int itemsPerPage = 10;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        parcelRepo = RepositoryManager.getInstance().getParcelRepository();
        setupTable();
        loadData();
        updatePagination();
        loadCurrentPageData();
        setupMenuHoverEffects();

        if (sidebarController != null) {
            sidebarController.setActiveMenu(AdminSidebarController.ActivePage.PARCEL);
        }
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
                        try {
                            Image editIcon = new Image(getClass().getResourceAsStream("/icon/EditIcon.png"));
                            ImageView editIconView = new ImageView(editIcon);
                            editIconView.setFitWidth(20);
                            editIconView.setFitHeight(20);
                            editIconView.setPreserveRatio(true);
                            editBtn.setGraphic(editIconView);
                        } catch (Exception e) {
                            System.err.println("Error loading EditIcon.png: " + e.getMessage());
                            editBtn.setText("Edit");
                        }                        editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; -fx-font-size: 16;");
                        editBtn.setOnAction(event -> {
                            Parcel parcel = getTableView().getItems().get(getIndex());
                            handleEditParcel(parcel);
                        });

                        // Setup Delete button
                        try {
                            Image deleteIcon = new Image(getClass().getResourceAsStream("/icon/DeleteIcon.png"));
                            ImageView deleteIconView = new ImageView(deleteIcon);
                            deleteIconView.setFitWidth(20);
                            deleteIconView.setFitHeight(20);
                            deleteIconView.setPreserveRatio(true);
                            deleteBtn.setGraphic(deleteIconView); 
                        } catch (Exception e) {
                            System.err.println("Error loading DeleteIcon.png: " + e.getMessage());
                            deleteBtn.setText("Delete"); 
                        }                         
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
                auth.logout();
                if (!SessionManager.getInstance().isLoggedIn()){
                    navigateToPage(event, "login.fxml");
                }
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
        if(parcel.getStatus() == ParcelStatus.Registered){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Cannot Delete Parcel");
            alert.setHeaderText("Parcel Already Registered");
            alert.setContentText("Parcel " + parcel.getID() + " is already registered and cannot be deleted.");
            alert.showAndWait();
        } else {
            System.out.println("Delete parcel: " + parcel.getID());
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Parcel");
            alert.setHeaderText("Delete Parcel Confirmation");
            alert.setContentText("Are you sure you want to delete parcel " + parcel.getID() + "?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
//                ParcelRepository parcelRepo = new ParcelRepository();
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

        // Create form fields with proper styling
        String fieldStyle = "-fx-background-color: white;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 12px;" +
                "-fx-font-size: 14px;" +
                "-fx-border-color: transparent;" +
                "-fx-pref-height: 45px;";

        TextField lengthField = new TextField();
        lengthField.setPromptText("Length");
        lengthField.setStyle(fieldStyle);

        TextField widthField = new TextField();
        widthField.setPromptText("Width");
        widthField.setStyle(fieldStyle);

        TextField heightField = new TextField();
        heightField.setPromptText("Height");
        heightField.setStyle(fieldStyle);

        TextField weightField = new TextField();
        weightField.setPromptText("Weight");
        weightField.setStyle(fieldStyle);

        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("electronics", "fashion", "books", "food", "document", "medicine", "other");
        typeComboBox.setPromptText("Type");
        typeComboBox.setStyle(fieldStyle);

        // Create labels with proper styling
        Label dimensionLabel = new Label("Dimension (cm)");
        Label weightLabel = new Label("Weight (g)");
        Label typeLabel = new Label("Type");

        String labelStyle = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333333; -fx-padding: 15px 0 8px 0;";
        dimensionLabel.setStyle(labelStyle);
        weightLabel.setStyle(labelStyle);
        typeLabel.setStyle(labelStyle);

        // Error Labels - initially hidden and not managed
        Label errorLabelLength = new Label("Length is required.");
        errorLabelLength.setStyle(
                "-fx-text-fill: #E74C3C;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 0 0 15px 0;"
        );
        errorLabelLength.setVisible(false);
        errorLabelLength.setManaged(false);

        Label errorLabelWidth = new Label("Width is required.");
        errorLabelWidth.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabelWidth.setVisible(false);
        errorLabelWidth.setManaged(false);

        Label errorLabelHeight = new Label("Height is required.");
        errorLabelHeight.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabelHeight.setVisible(false);
        errorLabelHeight.setManaged(false);

        Label errorLabelWeight = new Label("Weight is required.");
        errorLabelWeight.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabelWeight.setVisible(false);
        errorLabelWeight.setManaged(false);

        Label errorLabelType = new Label("Please select a type.");
        errorLabelType.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabelType.setVisible(false);
        errorLabelType.setManaged(false);

        Label errorLabelInvalidNumber = new Label("Please enter valid numbers for dimensions and weight.");
        errorLabelInvalidNumber.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px; -fx-padding: 10px 0 0 0;");
        errorLabelInvalidNumber.setVisible(false);
        errorLabelInvalidNumber.setManaged(false);

        Label errorLabelGeneral = new Label("Something went wrong when adding the parcel. Please try again.");
        errorLabelGeneral.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px; -fx-padding: 10px 0 0 0;");
        errorLabelGeneral.setVisible(false);
        errorLabelGeneral.setManaged(false);

        // Create form layout
        VBox formLayout = new VBox(8);
        formLayout.setPadding(new Insets(20));
        formLayout.getChildren().addAll(
                dimensionLabel,
                lengthField,
                errorLabelLength,
                widthField,
                errorLabelWidth,
                heightField,
                errorLabelHeight,
                weightLabel,
                weightField,
                errorLabelWeight,
                typeLabel,
                typeComboBox,
                errorLabelType,
                errorLabelInvalidNumber,
                errorLabelGeneral
        );

        dialog.getDialogPane().setContent(formLayout);

        // Create custom buttons
        ButtonType saveButtonType = new ButtonType("SAVE", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("CANCEL", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().addAll(cancelButtonType, saveButtonType);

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

        // Method to validate form and update save button state
        Runnable validateForm = () -> {
            String length = lengthField.getText();
            String width = widthField.getText();
            String height = heightField.getText();
            String weight = weightField.getText();
            String type = typeComboBox.getValue();

            boolean isValid = true;
            boolean isValidNumber = true;

            // Validate required fields
            if (length == null || length.trim().isEmpty()) {
                isValid = false;
            }
            if (width == null || width.trim().isEmpty()) {
                isValid = false;
            }
            if (height == null || height.trim().isEmpty()) {
                isValid = false;
            }
            if (weight == null || weight.trim().isEmpty()) {
                isValid = false;
            }
            if (type == null) {
                isValid = false;
            }

            // Validate numeric fields if they're not empty
            if (isValid) {
                try {
                    if (!length.trim().isEmpty()) Double.parseDouble(length);
                    if (!width.trim().isEmpty()) Double.parseDouble(width);
                    if (!height.trim().isEmpty()) Double.parseDouble(height);
                    if (!weight.trim().isEmpty()) Double.parseDouble(weight);
                } catch (NumberFormatException e) {
                    isValid = false;
                    isValidNumber = false;
                }
            }

            // Show/hide invalid number error
            if (!isValidNumber && !errorLabelInvalidNumber.isVisible()) {
                errorLabelInvalidNumber.setVisible(true);
                errorLabelInvalidNumber.setManaged(true);
                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelInvalidNumber);
                fade.setFromValue(0.0);
                fade.setToValue(1.0);
                fade.play();
            } else if (isValidNumber && errorLabelInvalidNumber.isVisible()) {
                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelInvalidNumber);
                fade.setFromValue(1.0);
                fade.setToValue(0.0);
                fade.setOnFinished(e -> {
                    errorLabelInvalidNumber.setVisible(false);
                    errorLabelInvalidNumber.setManaged(false);
                });
                fade.play();
            }

            // Enable/disable save button based on validation
            saveButton.setDisable(!isValid);

            // Change button appearance when disabled
            if (!isValid) {
                saveButton.setStyle(
                        "-fx-background-color: #CCCCCC;" +
                                "-fx-text-fill: #666666;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-size: 14px;" +
                                "-fx-background-radius: 8px;" +
                                "-fx-pref-width: 100px;" +
                                "-fx-pref-height: 40px;" +
                                "-fx-cursor: default;"
                );
            } else {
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
            }
        };

        // Live validation with fade animations for length field
        lengthField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                if (!errorLabelLength.isVisible()) {
                    errorLabelLength.setText("Length is required.");
                    errorLabelLength.setVisible(true);
                    errorLabelLength.setManaged(true);

                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelLength);
                    fade.setFromValue(0.0);
                    fade.setToValue(1.0);
                    fade.play();
                }
            } else {
                if (errorLabelLength.isVisible()) {
                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelLength);
                    fade.setFromValue(1.0);
                    fade.setToValue(0.0);
                    fade.setOnFinished(e -> {
                        errorLabelLength.setVisible(false);
                        errorLabelLength.setManaged(false);
                    });
                    fade.play();
                }
            }
            validateForm.run();
        });

        // Live validation for width field
        widthField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                if (!errorLabelWidth.isVisible()) {
                    errorLabelWidth.setText("Width is required.");
                    errorLabelWidth.setVisible(true);
                    errorLabelWidth.setManaged(true);

                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWidth);
                    fade.setFromValue(0.0);
                    fade.setToValue(1.0);
                    fade.play();
                }
            } else {
                if (errorLabelWidth.isVisible()) {
                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWidth);
                    fade.setFromValue(1.0);
                    fade.setToValue(0.0);
                    fade.setOnFinished(e -> {
                        errorLabelWidth.setVisible(false);
                        errorLabelWidth.setManaged(false);
                    });
                    fade.play();
                }
            }
            validateForm.run();
        });

        // Live validation for height field
        heightField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                if (!errorLabelHeight.isVisible()) {
                    errorLabelHeight.setText("Height is required.");
                    errorLabelHeight.setVisible(true);
                    errorLabelHeight.setManaged(true);

                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelHeight);
                    fade.setFromValue(0.0);
                    fade.setToValue(1.0);
                    fade.play();
                }
            } else {
                if (errorLabelHeight.isVisible()) {
                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelHeight);
                    fade.setFromValue(1.0);
                    fade.setToValue(0.0);
                    fade.setOnFinished(e -> {
                        errorLabelHeight.setVisible(false);
                        errorLabelHeight.setManaged(false);
                    });
                    fade.play();
                }
            }
            validateForm.run();
        });

        // Live validation for weight field
        weightField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                if (!errorLabelWeight.isVisible()) {
                    errorLabelWeight.setText("Weight is required.");
                    errorLabelWeight.setVisible(true);
                    errorLabelWeight.setManaged(true);

                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWeight);
                    fade.setFromValue(0.0);
                    fade.setToValue(1.0);
                    fade.play();
                }
            } else {
                if (errorLabelWeight.isVisible()) {
                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWeight);
                    fade.setFromValue(1.0);
                    fade.setToValue(0.0);
                    fade.setOnFinished(e -> {
                        errorLabelWeight.setVisible(false);
                        errorLabelWeight.setManaged(false);
                    });
                    fade.play();
                }
            }
            validateForm.run();
        });

        // Add listener for type combobox
        typeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && errorLabelType.isVisible()) {
                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelType);
                fade.setFromValue(1.0);
                fade.setToValue(0.0);
                fade.setOnFinished(e -> {
                    errorLabelType.setVisible(false);
                    errorLabelType.setManaged(false);
                });
                fade.play();
            }
            validateForm.run();
        });

        // Initial validation
        validateForm.run();

        saveButton.setOnAction(event -> {
            System.out.println("Save clicked - Starting parcel creation process");

            // Hide general error if visible
            if (errorLabelGeneral.isVisible()) {
                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelGeneral);
                fade.setFromValue(1.0);
                fade.setToValue(0.0);
                fade.setOnFinished(e -> {
                    errorLabelGeneral.setVisible(false);
                    errorLabelGeneral.setManaged(false);
                });
                fade.play();
            }

            String lengthStr = lengthField.getText();
            String widthStr = widthField.getText();
            String heightStr = heightField.getText();
            String weightStr = weightField.getText();
            String type = typeComboBox.getValue();

            // Double-check validation (this should always pass since button is disabled when invalid)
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

                    System.out.println("Creating parcel with:");
                    System.out.println("- Length: " + length);
                    System.out.println("- Width: " + width);
                    System.out.println("- Height: " + height);
                    System.out.println("- Weight: " + weight);
                    System.out.println("- Type: " + type);

                    // Create new parcel
                    Parcel newParcel = new Parcel(length, width, height, weight, type);
                    parcelRepo.addItem(newParcel);
                    System.out.println("Parcel saved successfully with ID: " + newParcel.getID());

                    // Update pagination and reload data
                    calculateTotalPages();
                    updatePagination();
                    loadData();

                    // Close dialog
                    dialog.close();

                } catch (NumberFormatException e) {
                    System.err.println("NumberFormatException during parcel creation: " + e.getMessage());
                    // This should not happen due to live validation, but just in case
                    if (!errorLabelInvalidNumber.isVisible()) {
                        errorLabelInvalidNumber.setVisible(true);
                        errorLabelInvalidNumber.setManaged(true);
                        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelInvalidNumber);
                        fade.setFromValue(0.0);
                        fade.setToValue(1.0);
                        fade.play();
                    }
                } catch (Exception e) {
                    System.err.println("Exception during parcel creation: " + e.getMessage());
                    e.printStackTrace();

                    // Show general error instead of alert
                    if (!errorLabelGeneral.isVisible()) {
                        errorLabelGeneral.setVisible(true);
                        errorLabelGeneral.setManaged(true);
                        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelGeneral);
                        fade.setFromValue(0.0);
                        fade.setToValue(1.0);
                        fade.play();
                    }
                }

            } else {
                // Show error labels for invalid fields (this should rarely happen since button is disabled)
                if (lengthStr == null || lengthStr.trim().isEmpty()) {
                    if (!errorLabelLength.isVisible()) {
                        errorLabelLength.setText("Length is required.");
                        errorLabelLength.setVisible(true);
                        errorLabelLength.setManaged(true);

                        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelLength);
                        fade.setFromValue(0.0);
                        fade.setToValue(1.0);
                        fade.play();
                    }
                }

                if (widthStr == null || widthStr.trim().isEmpty()) {
                    if (!errorLabelWidth.isVisible()) {
                        errorLabelWidth.setText("Width is required.");
                        errorLabelWidth.setVisible(true);
                        errorLabelWidth.setManaged(true);

                        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWidth);
                        fade.setFromValue(0.0);
                        fade.setToValue(1.0);
                        fade.play();
                    }
                }

                if (heightStr == null || heightStr.trim().isEmpty()) {
                    if (!errorLabelHeight.isVisible()) {
                        errorLabelHeight.setText("Height is required.");
                        errorLabelHeight.setVisible(true);
                        errorLabelHeight.setManaged(true);

                        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelHeight);
                        fade.setFromValue(0.0);
                        fade.setToValue(1.0);
                        fade.play();
                    }
                }

                if (weightStr == null || weightStr.trim().isEmpty()) {
                    if (!errorLabelWeight.isVisible()) {
                        errorLabelWeight.setText("Weight is required.");
                        errorLabelWeight.setVisible(true);
                        errorLabelWeight.setManaged(true);

                        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWeight);
                        fade.setFromValue(0.0);
                        fade.setToValue(1.0);
                        fade.play();
                    }
                }

                if (type == null) {
                    if (!errorLabelType.isVisible()) {
                        errorLabelType.setText("Please select a type.");
                        errorLabelType.setVisible(true);
                        errorLabelType.setManaged(true);

                        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelType);
                        fade.setFromValue(0.0);
                        fade.setToValue(1.0);
                        fade.play();
                    }
                }
            }
            event.consume();
        });
        dialog.setOnCloseRequest(e -> dialog.close());
        dialog.showAndWait();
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
        String fieldStyle = "-fx-background-color: white;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 12px;" +
                "-fx-font-size: 14px;" +
                "-fx-border-color: transparent;" +
                "-fx-pref-height: 45px;";

        TextField lengthField = new TextField();
        lengthField.setText(String.valueOf(existingParcel.getDimension().get("length")));
        lengthField.setPromptText("Length");
        lengthField.setStyle(fieldStyle);

        TextField widthField = new TextField();
        widthField.setText(String.valueOf(existingParcel.getDimension().get("width")));
        widthField.setPromptText("Width");
        widthField.setStyle(fieldStyle);

        TextField heightField = new TextField();
        heightField.setText(String.valueOf(existingParcel.getDimension().get("height")));
        heightField.setPromptText("Height");
        heightField.setStyle(fieldStyle);

        TextField weightField = new TextField();
        weightField.setText(String.valueOf(existingParcel.getWeight()));
        weightField.setPromptText("Weight");
        weightField.setStyle(fieldStyle);

        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("electronics", "fashion", "books", "food", "document", "medicine", "other");
        typeComboBox.setValue(existingParcel.getType()); // Set current value
        typeComboBox.setPromptText("Type");
        typeComboBox.setStyle(fieldStyle);

        // Create labels with proper styling
        Label dimensionLabel = new Label("Dimension (cm)");
        Label weightLabel = new Label("Weight (g)");
        Label typeLabel = new Label("Type");

        String labelStyle = "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #333333;" +
                "-fx-padding: 15px 0 8px 0;";

        dimensionLabel.setStyle(labelStyle);
        weightLabel.setStyle(labelStyle);
        typeLabel.setStyle(labelStyle);

        // Error Labels - initially hidden and not managed
        Label errorLabelLength = new Label("Length is required.");
        errorLabelLength.setStyle(
                "-fx-text-fill: #E74C3C;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 0 0 15px 0;"
        );
        errorLabelLength.setVisible(false);
        errorLabelLength.setManaged(false);

        Label errorLabelWidth = new Label("Width is required.");
        errorLabelWidth.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabelWidth.setVisible(false);
        errorLabelWidth.setManaged(false);

        Label errorLabelHeight = new Label("Height is required.");
        errorLabelHeight.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabelHeight.setVisible(false);
        errorLabelHeight.setManaged(false);

        Label errorLabelWeight = new Label("Weight is required.");
        errorLabelWeight.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabelWeight.setVisible(false);
        errorLabelWeight.setManaged(false);

        Label errorLabelType = new Label("Please select a type.");
        errorLabelType.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabelType.setVisible(false);
        errorLabelType.setManaged(false);

        Label errorLabelInvalidNumber = new Label("Please enter valid numbers.");
        errorLabelInvalidNumber.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px; -fx-padding: 10px 0 0 0;");
        errorLabelInvalidNumber.setVisible(false);
        errorLabelInvalidNumber.setManaged(false);

        // Create form layout
        VBox formLayout = new VBox(8);
        formLayout.setPadding(new Insets(20));
        formLayout.getChildren().addAll(
                dimensionLabel,
                lengthField,
                errorLabelLength,
                widthField,
                errorLabelWidth,
                heightField,
                errorLabelHeight,
                weightLabel,
                weightField,
                errorLabelWeight,
                typeLabel,
                typeComboBox,
                errorLabelType,
                errorLabelInvalidNumber
        );

        dialog.getDialogPane().setContent(formLayout);

        // Create custom buttons
        ButtonType saveButtonType = new ButtonType("SAVE", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("CANCEL", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().addAll(cancelButtonType, saveButtonType);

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

        // Method to validate form and update save button state
        Runnable validateForm = () -> {
            String length = lengthField.getText();
            String width = widthField.getText();
            String height = heightField.getText();
            String weight = weightField.getText();
            String type = typeComboBox.getValue();

            boolean isValid = true;
            boolean isValidNumber = true;

            // Validate required fields
            if (length == null || length.trim().isEmpty()) {
                isValid = false;
            }
            if (width == null || width.trim().isEmpty()) {
                isValid = false;
            }
            if (height == null || height.trim().isEmpty()) {
                isValid = false;
            }
            if (weight == null || weight.trim().isEmpty()) {
                isValid = false;
            }
            if (type == null) {
                isValid = false;
            }

            // Validate numeric fields if they're not empty
            if (isValid) {
                try {
                    if (!length.trim().isEmpty()) Double.parseDouble(length);
                    if (!width.trim().isEmpty()) Double.parseDouble(width);
                    if (!height.trim().isEmpty()) Double.parseDouble(height);
                    if (!weight.trim().isEmpty()) Double.parseDouble(weight);
                } catch (NumberFormatException e) {
                    isValid = false;
                    isValidNumber = false;
                }
            }

            // Show/hide invalid number error
            if (!isValidNumber && !errorLabelInvalidNumber.isVisible()) {
                errorLabelInvalidNumber.setVisible(true);
                errorLabelInvalidNumber.setManaged(true);
                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelInvalidNumber);
                fade.setFromValue(0.0);
                fade.setToValue(1.0);
                fade.play();
            } else if (isValidNumber && errorLabelInvalidNumber.isVisible()) {
                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelInvalidNumber);
                fade.setFromValue(1.0);
                fade.setToValue(0.0);
                fade.setOnFinished(e -> {
                    errorLabelInvalidNumber.setVisible(false);
                    errorLabelInvalidNumber.setManaged(false);
                });
                fade.play();
            }

            // Enable/disable save button based on validation
            saveButton.setDisable(!isValid);

            // Change button appearance when disabled
            if (!isValid) {
                saveButton.setStyle(
                        "-fx-background-color: #CCCCCC;" +
                                "-fx-text-fill: #666666;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-size: 14px;" +
                                "-fx-background-radius: 8px;" +
                                "-fx-pref-width: 100px;" +
                                "-fx-pref-height: 40px;" +
                                "-fx-cursor: default;"
                );
            } else {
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
            }
        };

        // Live validation with fade animations for length field
        lengthField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                if (!errorLabelLength.isVisible()) {
                    errorLabelLength.setText("Length is required.");
                    errorLabelLength.setVisible(true);
                    errorLabelLength.setManaged(true);

                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelLength);
                    fade.setFromValue(0.0);
                    fade.setToValue(1.0);
                    fade.play();
                }
            } else {
                if (errorLabelLength.isVisible()) {
                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelLength);
                    fade.setFromValue(1.0);
                    fade.setToValue(0.0);
                    fade.setOnFinished(e -> {
                        errorLabelLength.setVisible(false);
                        errorLabelLength.setManaged(false);
                    });
                    fade.play();
                }
            }
            validateForm.run();
        });

        // Live validation for width field
        widthField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                if (!errorLabelWidth.isVisible()) {
                    errorLabelWidth.setText("Width is required.");
                    errorLabelWidth.setVisible(true);
                    errorLabelWidth.setManaged(true);

                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWidth);
                    fade.setFromValue(0.0);
                    fade.setToValue(1.0);
                    fade.play();
                }
            } else {
                if (errorLabelWidth.isVisible()) {
                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWidth);
                    fade.setFromValue(1.0);
                    fade.setToValue(0.0);
                    fade.setOnFinished(e -> {
                        errorLabelWidth.setVisible(false);
                        errorLabelWidth.setManaged(false);
                    });
                    fade.play();
                }
            }
            validateForm.run();
        });

        // Live validation for height field
        heightField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                if (!errorLabelHeight.isVisible()) {
                    errorLabelHeight.setText("Height is required.");
                    errorLabelHeight.setVisible(true);
                    errorLabelHeight.setManaged(true);

                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelHeight);
                    fade.setFromValue(0.0);
                    fade.setToValue(1.0);
                    fade.play();
                }
            } else {
                if (errorLabelHeight.isVisible()) {
                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelHeight);
                    fade.setFromValue(1.0);
                    fade.setToValue(0.0);
                    fade.setOnFinished(e -> {
                        errorLabelHeight.setVisible(false);
                        errorLabelHeight.setManaged(false);
                    });
                    fade.play();
                }
            }
            validateForm.run();
        });

        // Live validation for weight field
        weightField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.trim().isEmpty()) {
                if (!errorLabelWeight.isVisible()) {
                    errorLabelWeight.setText("Weight is required.");
                    errorLabelWeight.setVisible(true);
                    errorLabelWeight.setManaged(true);

                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWeight);
                    fade.setFromValue(0.0);
                    fade.setToValue(1.0);
                    fade.play();
                }
            } else {
                if (errorLabelWeight.isVisible()) {
                    FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelWeight);
                    fade.setFromValue(1.0);
                    fade.setToValue(0.0);
                    fade.setOnFinished(e -> {
                        errorLabelWeight.setVisible(false);
                        errorLabelWeight.setManaged(false);
                    });
                    fade.play();
                }
            }
            validateForm.run();
        });

        // Add listener for type combobox
        typeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && errorLabelType.isVisible()) {
                FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabelType);
                fade.setFromValue(1.0);
                fade.setToValue(0.0);
                fade.setOnFinished(e -> {
                    errorLabelType.setVisible(false);
                    errorLabelType.setManaged(false);
                });
                fade.play();
            }
            validateForm.run();
        });

        validateForm.run();
        dialog.setOnCloseRequest(e -> dialog.close());

        dialog.showAndWait().ifPresent(response -> {
            if (response == saveButtonType) {
                String lengthStr = lengthField.getText();
                String widthStr = widthField.getText();
                String heightStr = heightField.getText();
                String weightStr = weightField.getText();
                String type = typeComboBox.getValue();

                // Double-check validation (this should always pass since button is disabled when invalid)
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
                        loadData();

                        System.out.println("Parcel updated: ID=" + existingParcel.getID() +
                                ", L=" + length + ", W=" + width + ", H=" + height +
                                ", Weight=" + weight + ", Type=" + type);

                    } catch (NumberFormatException | IOException e) {
                        // This should not happen since validation prevents invalid numbers
                        System.err.println("Unexpected error during parcel update: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
        });
    }
}