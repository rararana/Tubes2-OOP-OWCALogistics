package com.labpro.controller;

// import com.labpro.base.Identifiable;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.labpro.enums.Gender;
import com.labpro.model.Courier;
import com.labpro.plugin.Plugin;
import com.labpro.plugin.PluginLoader;
import com.labpro.plugin.ReportCourierPlugin;
import com.labpro.repository.CourierRepository;
import com.labpro.service.Authentication;
import com.labpro.service.CourierManager;
import com.labpro.service.RepositoryManager;
import com.labpro.service.SessionManager;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;

public class CourierController implements Initializable {

    @FXML
    private HBox overviewMenuItem;
    @FXML
    private HBox shipmentMenuItem;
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
    private HBox menuCourier;

    @FXML
    private TableView<Courier> courierTable;
    @FXML
    private TableColumn<Courier, String> photoColumn;
    @FXML
    private TableColumn<Courier, String> nameColumn;
    @FXML
    private TableColumn<Courier, String> genderColumn;
    @FXML
    private TableColumn<Courier, String> dateOfBirthColumn;
    @FXML
    private TableColumn<Courier, Void> actionsColumn;

    @FXML
    private Label pageLabel;

    @FXML
    private AdminSidebarController sidebarController;

    private Authentication auth = new Authentication();
    private ObservableList<Courier> courierData;
    private CourierRepository courierRepo;
    private List<Courier> allCouriers;
    private CourierManager courierManager = new CourierManager();
    private int currentPage = 1;
    private int totalPages = 1;
    private final int itemsPerPage = 5;
    private String selectedPhotoPath;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        courierRepo = RepositoryManager.getInstance().getCourierRepository();
        setupTable();
        loadData();
        updatePagination();
        loadCurrentPageData();
        setupMenuHoverEffects();
        loadPluginWidget();

        if (sidebarController != null) {
            sidebarController.setActiveMenu(AdminSidebarController.ActivePage.COURIER);
        }
    }
    private void loadPluginWidget() {
        System.out.println("DEBUG MASUK LOAD PLUGIN WIDGET KURIR");
        for (Plugin plugin : PluginLoader.getAllPlugins()) {
            if (plugin instanceof ReportCourierPlugin) {
                Node widget = plugin.getWidget();
                ReportCourierPlugin courierPlugin = (ReportCourierPlugin) plugin;
                System.out.println("DEBUG OKEIN");
                // Replace placeholder label with the plugin's widget
                menuCourier.getChildren().add(widget);
                courierPlugin.setDataSupplier(() -> {
                    return allCouriers;
                });
                return;
            }
        }
    }

    private void setupMenuHoverEffects() {
        // Add hover effects to menu items
        addMenuHoverEffect(overviewMenuItem);
        addMenuHoverEffect(shipmentMenuItem);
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

    private String resolveImagePath(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return null;
        }

        // Jika path sudah "images/filename.jpg", tambahkan "data/" di depan
        if (relativePath.startsWith("images/")) {
            return "app/data/" + relativePath;
        }

        // Jika hanya filename, tambahkan full path
        if (!relativePath.contains("/") && !relativePath.contains("\\")) {
            return "app/data/images/" + relativePath;
        }

        return relativePath;
    }

    private void setupTable() {
        // Disable table scrolling
        courierTable.setRowFactory(tv -> {
            TableRow<Courier> row = new TableRow<>();
            return row;
        });

        // Set table policy to disable scrollbars
        courierTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Setup Photo column with actual image loading
        photoColumn.setCellValueFactory(new PropertyValueFactory<>("photo"));
        photoColumn.setCellFactory(column -> new TableCell<Courier, String>() {
            private final ImageView imageView = new ImageView();
            private final Button imageButton = new Button();

            {
                // Setup button styling
                imageButton.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
                imageButton.setOnAction(event -> {
                    // Get courier data dari current row
                    Courier courier = getTableView().getItems().get(getIndex());
                    if (courier != null && courier.getPhoto() != null) {
                        showFullImage(courier.getPhoto(), courier.getCourierName());
                    }
                });
            }

            @Override
            protected void updateItem(String photoPath, boolean empty) {
                super.updateItem(photoPath, empty);

                if (empty || photoPath == null || photoPath.isEmpty()) {
                    setGraphic(null);
                } else {
                    try {
                        String actualPath = resolveImagePath(photoPath);
                        File imageFile = new File(actualPath);

                        if (imageFile.exists()) {
                            Image image = new Image(imageFile.toURI().toString());
                            imageView.setImage(image);
                            imageView.setFitWidth(50);
                            imageView.setFitHeight(50);
                            imageView.setPreserveRatio(true);
                            imageView.setSmooth(true);

                            // Set image ke button
                            imageButton.setGraphic(imageView);
                            imageButton.setPrefSize(55, 55);

                            // Tooltip untuk user guidance
                            Tooltip tooltip = new Tooltip("Click to view full image");
                            Tooltip.install(imageButton, tooltip);

                            setGraphic(imageButton);
                        } else {
                            Label noImageLabel = new Label("No Image");
                            noImageLabel.setStyle("-fx-text-fill: gray;");
                            setGraphic(noImageLabel);
                        }
                    } catch (Exception e) {
                        Label errorLabel = new Label("Error");
                        errorLabel.setStyle("-fx-text-fill: red;");
                        setGraphic(errorLabel);
                    }
                }
            }
        });

        // Setup other columns with correct property names
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("courierName"));
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        dateOfBirthColumn.setCellValueFactory(new PropertyValueFactory<>("birthDate"));

        // Setup Actions column with Edit and Delete buttons
        actionsColumn.setCellFactory(new Callback<TableColumn<Courier, Void>, TableCell<Courier, Void>>() {
            @Override
            public TableCell<Courier, Void> call(TableColumn<Courier, Void> param) {
                return new TableCell<Courier, Void>() {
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
                        }
                        editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; -fx-font-size: 16;");
                        editBtn.setOnAction(event -> {
                            Courier courier = getTableView().getItems().get(getIndex());
                            handleEditCourier(courier);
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
                            Courier courier = getTableView().getItems().get(getIndex());
                            handleDeleteCourier(courier);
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

        courierData = FXCollections.observableArrayList();
        courierTable.setItems(courierData);
    }

    private void showFullImage(String photoPath, String courierName) {
        if (photoPath == null || photoPath.isEmpty()) {
            showError("No Image", "No image available for this courier.");
            return;
        }

        try {
            String actualPath = resolveImagePath(photoPath);
            File imageFile = new File(actualPath);

            if (!imageFile.exists()) {
                showError("Image Not Found", "Image file not found: " + actualPath);
                return;
            }

            Image image = new Image(imageFile.toURI().toString());
            ImageView fullImageView = new ImageView(image);

            // Calculate optimal size
            double maxWidth = 600;
            double maxHeight = 500;

            if (image.getWidth() > maxWidth || image.getHeight() > maxHeight) {
                fullImageView.setFitWidth(maxWidth);
                fullImageView.setFitHeight(maxHeight);
                fullImageView.setPreserveRatio(true);
            }

            fullImageView.setSmooth(true);

            // Create dialog
            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Courier Photo - " + courierName);
            dialog.setHeaderText(null);

            // Add image to scroll pane for large images
            ScrollPane scrollPane = new ScrollPane();
            scrollPane.setContent(fullImageView);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setPrefSize(Math.min(image.getWidth() + 20, maxWidth + 20),
                    Math.min(image.getHeight() + 20, maxHeight + 20));

            dialog.getDialogPane().setContent(scrollPane);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

            // Style the dialog
            dialog.getDialogPane().setStyle("-fx-padding: 10;");

            dialog.showAndWait();

        } catch (Exception e) {
            System.err.println("Error showing full image: " + e.getMessage());
            showError("Error", "Cannot display image: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            allCouriers = courierManager.getAllCouriers(false); 

            System.out.println("Loaded " + allCouriers.size() + " non-deleted couriers");

            calculateTotalPages();
            updatePagination();
            loadCurrentPageData();


        } catch (IOException exception) {
            System.err.println("Error loading courier data: " + exception.getMessage());
            allCouriers = new ArrayList<>();
            courierData = FXCollections.observableArrayList();
            courierTable.setItems(courierData);
        }
    }

    private void calculateTotalPages() {
        totalPages = (int) Math.ceil((double) allCouriers.size() / itemsPerPage);
        if (totalPages == 0) totalPages = 1;
    }

    private void loadCurrentPageData() {
        courierData.clear();

        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, allCouriers.size());

        for (int i = startIndex; i < endIndex; i++) {
            courierData.add(allCouriers.get(i));
        }
        courierTable.refresh();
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

            System.out.println("Successfully navigated to profile page");

        } catch (IOException e) {
            showError("Navigation Error", "Gagal memuat halaman profile: " + e.getMessage());
        } catch (Exception e) {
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
        // Already on Courier page
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        System.out.println("Parcel clicked");
        navigateToPage(event, "parcel.fxml");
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
    private void handleAddNewCourier() {
        System.out.println("Add New Courier clicked");
        showAddCourierDialog();
    }

    private void handleEditCourier(Courier courier) {
        System.out.println("Edit courier: " + courier.getCourierName());
        showEditCourierDialog(courier);
    }

    private void handleDeleteCourier(Courier courier) {
        System.out.println("Delete courier: " + courier.getCourierName());
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Courier");
        alert.setHeaderText("Delete Courier Confirmation");
        alert.setContentText("Are you sure you want to delete " + courier.getCourierName() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // CourierRepository courierRepo = new CourierRepository();
                try {
                    courierManager.softDeleteCourier(courier.getID());
                    System.out.println("Courier deleted (soft): " + courier.getID());                    
                    loadData();                 
                } catch (IOException e) {
                    showError("Delete Courier Exception", "Error deleting courier");
                }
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

    public void showAddCourierDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Courier");
        dialog.setHeaderText(null);

        dialog.getDialogPane().setStyle(
                "-fx-background-color: #B8D4F0;" +
                "-fx-padding: 20px;" +
                "-fx-font-family: 'System';"
        );

        // --- Create form fields with proper styling ---
        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        String fieldStyle = "-fx-background-color: white;" +
                            "-fx-background-radius: 8px;" +
                            "-fx-padding: 12px;" +
                            "-fx-font-size: 14px;" +
                            "-fx-border-color: transparent;" +
                            "-fx-pref-height: 45px;";
        nameField.setStyle(fieldStyle);

        ComboBox<Gender> genderComboBox = new ComboBox<>();
        genderComboBox.getItems().addAll(Gender.values());
        genderComboBox.setPromptText("Select Gender");
        genderComboBox.setStyle(fieldStyle);

        DatePicker dateOfBirthPicker = new DatePicker();
        dateOfBirthPicker.setPromptText("Date of Birth");
        dateOfBirthPicker.setStyle(fieldStyle);

        // --- Photo Upload Components ---
        Button selectPhotoButton = new Button("Select Photo");
        selectPhotoButton.setStyle(fieldStyle);

        ImageView photoPreview = new ImageView();
        photoPreview.setFitWidth(100);
        photoPreview.setFitHeight(100);
        photoPreview.setPreserveRatio(true);
        photoPreview.setStyle("-fx-padding: 0 0 10px 0;");

        selectPhotoButton.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Courier Photo");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                    new FileChooser.ExtensionFilter("All Files", "*.*")
            );

            File selectedFile = fileChooser.showOpenDialog(dialog.getOwner());
            if (selectedFile != null) {
                this.selectedPhotoPath = selectedFile.getAbsolutePath();
                try {
                    Image image = new Image(selectedFile.toURI().toString());
                    photoPreview.setImage(image);
                } catch (Exception e) {
                    System.err.println("Error loading image: " + e.getMessage());
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setTitle("Image Load Error");
                    errorAlert.setHeaderText("Failed to load selected image.");
                    errorAlert.setContentText("Please ensure the selected file is a valid image.");
                    errorAlert.showAndWait();
                }
            }
        });

        String labelStyle = "-fx-font-size: 16px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: #333333;" +
                            "-fx-padding: 0 0 8px 0;";

        Label nameLabel = new Label("Full Name:");
        nameLabel.setStyle(labelStyle);

        String subsequentLabelStyle = "-fx-font-size: 16px;" +
                                      "-fx-font-weight: bold;" +
                                      "-fx-text-fill: #333333;" +
                                      "-fx-padding: 15px 0 8px 0;";

        Label genderLabel = new Label("Gender:");
        genderLabel.setStyle(subsequentLabelStyle);

        Label dateOfBirthLabel = new Label("Date of Birth:");
        dateOfBirthLabel.setStyle(subsequentLabelStyle);

        Label photoLabel = new Label("Photo:");
        photoLabel.setStyle(subsequentLabelStyle);

        // --- Create form layout ---
        VBox formLayout = new VBox();
        formLayout.setSpacing(8);
        formLayout.getChildren().addAll(
                photoLabel,
                selectPhotoButton,
                photoPreview,
                nameLabel,
                nameField,
                genderLabel,
                genderComboBox,
                dateOfBirthLabel,
                dateOfBirthPicker
        );
        formLayout.setPadding(new Insets(20, 20, 20, 20)); // Padding for the VBox itself

        dialog.getDialogPane().setContent(formLayout);

        // --- Create custom buttons ---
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
                String name = nameField.getText();
                Gender gender = genderComboBox.getValue();
                LocalDate dateOfBirth = dateOfBirthPicker.getValue();
                
                // Gunakan selectedPhotoPath yang sudah disimpan
                String photoPath = this.selectedPhotoPath; 
                if (photoPath == null || photoPath.trim().isEmpty()) {
                    photoPath = "default_photo.jpg";
                    System.out.println("Please add a photo.");
                }

                if (name != null && !name.trim().isEmpty() &&
                    gender != null &&
                    dateOfBirth != null && 
                    !photoPath.trim().isEmpty()) { 

                    // CourierRepository courierRepo = new CourierRepository();
                    Courier newCourier = new Courier(name, gender, photoPath, dateOfBirth);
                    try {
                        courierRepo.addItem(newCourier);
                    } catch (IOException e1) {
                    }

                    calculateTotalPages();
                    updatePagination();
                    loadCurrentPageData();

                    System.out.println("New courier added: " + newCourier.getCourierName() + " with photo: " + newCourier.getPhoto());

                } else {
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Incomplete Information");
                    alert.setHeaderText("Please fill in all required fields and select a photo for the new courier.");
                    alert.showAndWait();
                }
            }
        });
    }

    public void showEditCourierDialog(Courier courier) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Courier");
        dialog.setHeaderText(null);

        // --- Salin gaya dialog utama ---
        dialog.getDialogPane().setStyle(
                "-fx-background-color: #B8D4F0;" +
                        "-fx-padding: 20px;" +
                        "-fx-font-family: 'System';"
        );

        // --- Create form fields with proper styling ---
        TextField nameField = new TextField(courier.getCourierName());
        nameField.setPromptText("Full Name");
        String fieldStyle = "-fx-background-color: white;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 12px;" +
                "-fx-font-size: 14px;" +
                "-fx-border-color: transparent;" +
                "-fx-pref-height: 45px;";
        nameField.setStyle(fieldStyle);

        ComboBox<Gender> genderComboBox = new ComboBox<>();
        genderComboBox.getItems().addAll(Gender.values());
        genderComboBox.setPromptText("Select Gender");
        genderComboBox.setValue(courier.getGender());
        genderComboBox.setStyle(fieldStyle);

        DatePicker dateOfBirthPicker = new DatePicker();
        dateOfBirthPicker.setPromptText("Date of Birth");
        dateOfBirthPicker.setValue(courier.getBirthDate());
        dateOfBirthPicker.setStyle(fieldStyle);

        // --- Photo Upload Components ---
        Button selectPhotoButton = new Button("Select Photo");
        selectPhotoButton.setStyle(fieldStyle);

        ImageView photoPreview = new ImageView();
        photoPreview.setFitWidth(100);
        photoPreview.setFitHeight(100);
        photoPreview.setPreserveRatio(true);
        photoPreview.setStyle("-fx-padding: 0 0 10px 0;");

        // Inisialisasi photoPreview dengan foto kurir yang sudah ada
        if (courier.getPhoto() != null && !courier.getPhoto().trim().isEmpty()) {
            try {
                File existingPhotoFile = new File(courier.getPhoto());
                if (existingPhotoFile.exists()) {
                    Image existingImage = new Image(existingPhotoFile.toURI().toString());
                    photoPreview.setImage(existingImage);
                    this.selectedPhotoPath = courier.getPhoto();
                } else {
                    System.err.println("Existing photo file not found: " + courier.getPhoto());
                    this.selectedPhotoPath = null;
                }
            } catch (Exception e) {
                System.err.println("Error loading existing image: " + e.getMessage());
                this.selectedPhotoPath = null;
            }
        } else {
            this.selectedPhotoPath = null;
        }


        // --- Event handler for photo selection (sama seperti Add) ---
        selectPhotoButton.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Courier Photo");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                    new FileChooser.ExtensionFilter("All Files", "*.*")
            );

            File newSelectedFile = fileChooser.showOpenDialog(dialog.getOwner());
            if (newSelectedFile != null) {
                this.selectedPhotoPath = newSelectedFile.getAbsolutePath();
                try {
                    Image image = new Image(newSelectedFile.toURI().toString());
                    photoPreview.setImage(image);
                } catch (Exception e) {
                    System.err.println("Error loading image: " + e.getMessage());
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setTitle("Image Load Error");
                    errorAlert.setHeaderText("Failed to load selected image.");
                    errorAlert.setContentText("Please ensure the selected file is a valid image.");
                    errorAlert.showAndWait();
                }
            }
        });

        // --- Create labels with proper styling ---
        String labelStyle = "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #333333;" +
                "-fx-padding: 0 0 8px 0;";

        Label nameLabel = new Label("Full Name:");
        nameLabel.setStyle(labelStyle);

        String subsequentLabelStyle = "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #333333;" +
                "-fx-padding: 15px 0 8px 0;";

        Label genderLabel = new Label("Gender:");
        genderLabel.setStyle(subsequentLabelStyle);

        Label dateOfBirthLabel = new Label("Date of Birth:");
        dateOfBirthLabel.setStyle(subsequentLabelStyle);

        Label photoLabel = new Label("Photo:");
        photoLabel.setStyle(subsequentLabelStyle);


        // --- Create form layout (sama seperti Add) ---
        VBox formLayout = new VBox();
        formLayout.setSpacing(8);
        formLayout.getChildren().addAll(
                photoLabel,
                selectPhotoButton,
                photoPreview,
                nameLabel,
                nameField,
                genderLabel,
                genderComboBox,
                dateOfBirthLabel,
                dateOfBirthPicker
        );
        formLayout.setPadding(new Insets(20, 20, 20, 20));

        dialog.getDialogPane().setContent(formLayout);

        // --- Create custom buttons (sama seperti Add) ---
        ButtonType saveButtonType = new ButtonType("SAVE", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("CANCEL", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().addAll(cancelButtonType, saveButtonType);

        // --- Style the buttons after they are added to the dialog pane ---
        Platform.runLater(() -> {
            Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
            if (saveButton != null) {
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

            Button cancelButton = (Button) dialog.getDialogPane().lookupButton(cancelButtonType);
            if (cancelButton != null) {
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
            }
        });

        // Add close button (X) functionality
        dialog.setOnCloseRequest(e -> dialog.close());

        dialog.showAndWait().ifPresent(response -> {
            if (response == saveButtonType) {
                String name = nameField.getText();
                Gender gender = genderComboBox.getValue();
                LocalDate dateOfBirth = dateOfBirthPicker.getValue();
                
                String photoPath = this.selectedPhotoPath; 
                if (photoPath == null || photoPath.trim().isEmpty()) {
                    Alert noPhotoAlert = new Alert(Alert.AlertType.WARNING);
                    noPhotoAlert.setTitle("Missing Photo");
                    noPhotoAlert.setHeaderText(null);
                    noPhotoAlert.setContentText("Please select a photo for the courier.");
                    noPhotoAlert.showAndWait();
                    return;
                }

                if (name != null && !name.trim().isEmpty() &&
                    gender != null &&
                    dateOfBirth != null) {
                    
                    courier.setCourierName(name);
                    courier.setGender(gender);
                    courier.setBirthDate(dateOfBirth);
                    courier.setPhoto(photoPath);

                    // CourierRepository courierRepo = new CourierRepository();
                    try {
                        courierRepo.update(courier);

                    } catch (IOException e1) {
                        Alert errorAlert = new Alert(Alert.AlertType.ERROR, "Failed to update courier: " + e1.getMessage());
                        errorAlert.showAndWait();
                    }

                    calculateTotalPages();
                    updatePagination();
                    loadCurrentPageData();
                    // courierTable.refresh();

                    System.out.println("Courier updated: " + courier.getCourierName() + " with photo: " + courier.getPhoto());

                } else {
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Incomplete Information");
                    alert.setHeaderText("Please fill in all required fields.");
                    alert.showAndWait();
                }
            }
        });
    }
}