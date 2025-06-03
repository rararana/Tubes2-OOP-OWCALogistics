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
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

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
            System.out.println("Loaded " + allParcels.size() + " parcels"); // PERBAIKAN: print yang benar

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
                allParcels.remove(parcel);
                calculateTotalPages();

                // Adjust current page if necessary
                if (currentPage > totalPages && totalPages > 0) {
                    currentPage = totalPages;
                }

                updatePagination();
                loadCurrentPageData();
                System.out.println("Parcel deleted: " + parcel.getID());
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
        dialog.setHeaderText("Enter parcel information");

        // Create form fields
        TextField idField = new TextField();
        idField.setPromptText("Parcel ID");

        TextField dimensionField = new TextField();
        dimensionField.setPromptText("Dimension (L x W x H cm)");

        TextField weightField = new TextField();
        weightField.setPromptText("Weight (grams)");

        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Electronics", "Clothing", "Books", "Food", "Furniture", "Accessories", "Sports", "Health", "Other");
        typeComboBox.setPromptText("Select Type");

        // Create form layout
        javafx.scene.layout.VBox formLayout = new javafx.scene.layout.VBox(10);
        formLayout.getChildren().addAll(
                new Label("ID:"), idField,
                new Label("Dimension:"), dimensionField,
                new Label("Weight:"), weightField,
                new Label("Type:"), typeComboBox
        );
        formLayout.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(formLayout);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String id = idField.getText();
                String dimension = dimensionField.getText();
                String weight = weightField.getText();
                String type = typeComboBox.getValue();

                if (id != null && !id.trim().isEmpty() &&
                        dimension != null && !dimension.trim().isEmpty() &&
                        weight != null && !weight.trim().isEmpty() &&
                        type != null) {

                    // FIX IN CRUD
                    //Parcel newParcel = new Parcel(id, dimension, weight, type);
                    //allParcels.add(newParcel);

                    calculateTotalPages();
                    updatePagination();
                    loadCurrentPageData();

                    System.out.println("New parcel added: " + id);
                }
            }
        });
    }

    private void showEditParcelDialog(Parcel parcel) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Parcel");
        dialog.setHeaderText("Edit parcel information");

        // Create form fields with current values
        TextField idField = new TextField(String.valueOf(parcel.getID()));
        TextField dimensionField = new TextField(String.valueOf(parcel.getDimension()));
        TextField weightField = new TextField(String.valueOf(parcel.getWeight()));

        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Electronics", "Clothing", "Books", "Food", "Furniture", "Accessories", "Sports", "Health", "Other");
        typeComboBox.setValue(parcel.getType());

        // Create form layout
        javafx.scene.layout.VBox formLayout = new javafx.scene.layout.VBox(10);
        formLayout.getChildren().addAll(
                new Label("ID:"), idField,
                new Label("Dimension:"), dimensionField,
                new Label("Weight:"), weightField,
                new Label("Type:"), typeComboBox
        );
        formLayout.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(formLayout);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String id = idField.getText();
                String dimension = dimensionField.getText();
                String weight = weightField.getText();
                String type = typeComboBox.getValue();

                if (id != null && !id.trim().isEmpty() &&
                        dimension != null && !dimension.trim().isEmpty() &&
                        weight != null && !weight.trim().isEmpty() &&
                        type != null) {

//                    parcel.setID(id);
//                    parcel.setDimension(dimension);
//                    parcel.setWeight(weight);
//                    parcel.setType(type);

                    parcelTable.refresh();
                    System.out.println("Parcel updated: " + id);
                }
            }
        });
    }
}