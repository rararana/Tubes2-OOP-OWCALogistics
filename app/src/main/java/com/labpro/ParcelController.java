package com.labpro;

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
    private final int itemsPerPage = 5;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        loadSampleData();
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

        // Setup columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dimensionColumn.setCellValueFactory(new PropertyValueFactory<>("dimension"));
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

    private void loadSampleData() {
        allParcels = new ArrayList<>();

        // Add sample parcel data - more than 5 to test pagination
        allParcels.add(new Parcel("1001", "20x15x10", "500", "Electronics"));
        allParcels.add(new Parcel("1002", "30x25x15", "1200", "Clothing"));
        allParcels.add(new Parcel("1003", "15x10x8", "250", "Books"));
        allParcels.add(new Parcel("1004", "25x20x12", "800", "Food"));
        allParcels.add(new Parcel("1005", "40x30x20", "2000", "Furniture"));
        allParcels.add(new Parcel("1006", "10x8x5", "150", "Accessories"));
        allParcels.add(new Parcel("1007", "35x28x18", "1500", "Sports"));
        allParcels.add(new Parcel("1008", "22x18x14", "650", "Health"));

        calculateTotalPages();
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
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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

            Scene scene = new Scene(root, width, height);
            currentStage.setScene(scene);
            currentStage.setTitle("Delivora - Overview");

            FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

            System.out.println("Successfully navigated to overview page");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Navigation Error", "Gagal memuat halaman overview: " + e.getMessage());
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

            Scene scene = new Scene(root, width, height);
            currentStage.setScene(scene);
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

            Scene scene = new Scene(root, width, height);
            currentStage.setScene(scene);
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

    private void navigateToProfile(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/profile.fxml");

            loader.setLocation(fxmlLocation);
            Parent root = loader.load();

            Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene shipmentScene = new Scene(root, width, height);
            currentStage.setScene(shipmentScene);
            currentStage.setTitle("Delivora - Profile");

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
    private void handleOverviewClick(MouseEvent event) {
        System.out.println("Overview clicked");
        navigateToOverview(event);
    }

    @FXML
    private void handleShipmentClick(MouseEvent event) {
        System.out.println("Shipment clicked");
        navigateToShipment(event);
    }

    @FXML
    private void handleCourierClick(MouseEvent event) {
        System.out.println("Courier clicked");
        navigateToCourier(event);
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        System.out.println("Parcel clicked");
        // Already on Parcel page
    }

    @FXML
    private void handleProfileClick(MouseEvent event) {
        System.out.println("Profile clicked");
        navigateToProfile(event);
    }

    @FXML
    private void handleSettingsClick(MouseEvent event) {
        System.out.println("Settings clicked");
        // Navigate to Settings page
    }

    @FXML
    private void handleLogoutClick() {
        System.out.println("Logout clicked");
        // Handle logout
    }

    // Action handlers
    @FXML
    private void handleAddNewParcel() {
        System.out.println("Add New Parcel clicked");
        showAddParcelDialog();
    }

    private void handleEditParcel(Parcel parcel) {
        System.out.println("Edit parcel: " + parcel.getId());
        showEditParcelDialog(parcel);
    }

    private void handleDeleteParcel(Parcel parcel) {
        System.out.println("Delete parcel: " + parcel.getId());
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Parcel");
        alert.setHeaderText("Delete Parcel Confirmation");
        alert.setContentText("Are you sure you want to delete parcel " + parcel.getId() + "?");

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
                System.out.println("Parcel deleted: " + parcel.getId());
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

                    Parcel newParcel = new Parcel(id, dimension, weight, type);
                    allParcels.add(newParcel);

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
        TextField idField = new TextField(parcel.getId());
        TextField dimensionField = new TextField(parcel.getDimension());
        TextField weightField = new TextField(parcel.getWeight());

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

                    parcel.setId(id);
                    parcel.setDimension(dimension);
                    parcel.setWeight(weight);
                    parcel.setType(type);

                    parcelTable.refresh();
                    System.out.println("Parcel updated: " + id);
                }
            }
        });
    }

    // Inner class for Parcel data model
    public static class Parcel {
        private SimpleStringProperty id;
        private SimpleStringProperty dimension;
        private SimpleStringProperty weight;
        private SimpleStringProperty type;

        public Parcel(String id, String dimension, String weight, String type) {
            this.id = new SimpleStringProperty(id);
            this.dimension = new SimpleStringProperty(dimension);
            this.weight = new SimpleStringProperty(weight);
            this.type = new SimpleStringProperty(type);
        }

        // Getters
        public String getId() { return id.get(); }
        public String getDimension() { return dimension.get(); }
        public String getWeight() { return weight.get(); }
        public String getType() { return type.get(); }

        // Setters
        public void setId(String id) { this.id.set(id); }
        public void setDimension(String dimension) { this.dimension.set(dimension); }
        public void setWeight(String weight) { this.weight.set(weight); }
        public void setType(String type) { this.type.set(type); }

        // Property getters (for TableView binding)
        public SimpleStringProperty idProperty() { return id; }
        public SimpleStringProperty dimensionProperty() { return dimension; }
        public SimpleStringProperty weightProperty() { return weight; }
        public SimpleStringProperty typeProperty() { return type; }
    }
}