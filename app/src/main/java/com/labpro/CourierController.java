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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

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

    private ObservableList<Courier> courierData;
    private List<Courier> allCouriers; // Store all courier data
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

    private void setupTable() {
        // Disable table scrolling
        courierTable.setRowFactory(tv -> {
            TableRow<Courier> row = new TableRow<>();
            return row;
        });

        // Set table policy to disable scrollbars
        courierTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Setup Photo column with placeholder image
        photoColumn.setCellValueFactory(new PropertyValueFactory<>("photo"));
        photoColumn.setCellFactory(new Callback<TableColumn<Courier, String>, TableCell<Courier, String>>() {
            @Override
            public TableCell<Courier, String> call(TableColumn<Courier, String> param) {
                return new TableCell<Courier, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setGraphic(null);
                        } else {
                            // Create a fixed-size placeholder rectangle
                            Region placeholder = new Region();
                            placeholder.setPrefSize(40, 40);
                            placeholder.setMinSize(40, 40);
                            placeholder.setMaxSize(40, 40);
                            placeholder.setStyle("-fx-background-color: #C8E6FF; -fx-background-radius: 6;");
                            setGraphic(placeholder);
                        }
                        setAlignment(Pos.CENTER);
                    }
                };
            }
        });

        // Setup other columns
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        dateOfBirthColumn.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));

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
                        editBtn.setText("✏");
                        editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; -fx-font-size: 16;");
                        editBtn.setOnAction(event -> {
                            Courier courier = getTableView().getItems().get(getIndex());
                            handleEditCourier(courier);
                        });

                        // Setup Delete button
                        deleteBtn.setText("🗑");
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

    private void loadSampleData() {
        allCouriers = new ArrayList<>();

        // Add sample courier data - more than 5 to test pagination
        allCouriers.add(new Courier("photo1.jpg", "John Doe", "Man", "1990-01-15"));
        allCouriers.add(new Courier("photo2.jpg", "Jane Smith", "Woman", "1985-05-20"));
        allCouriers.add(new Courier("photo3.jpg", "Mike Johnson", "Man", "1992-03-10"));
        allCouriers.add(new Courier("photo4.jpg", "Sarah Wilson", "Woman", "1988-07-25"));
        allCouriers.add(new Courier("photo5.jpg", "David Brown", "Man", "1995-11-30"));
        allCouriers.add(new Courier("photo6.jpg", "Emily Davis", "Woman", "1991-09-18"));
        allCouriers.add(new Courier("photo7.jpg", "Chris Miller", "Man", "1987-12-05"));
        allCouriers.add(new Courier("photo8.jpg", "Lisa Garcia", "Woman", "1993-04-22"));

        calculateTotalPages();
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
        // Already on Courier page
    }

    @FXML
    private void handleParcelClick(MouseEvent event) {
        System.out.println("Parcel clicked");
        navigateToParcel(event);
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
    private void handleAddNewCourier() {
        System.out.println("Add New Courier clicked");
        showAddCourierDialog();
    }

    private void handleEditCourier(Courier courier) {
        System.out.println("Edit courier: " + courier.getName());
        showEditCourierDialog(courier);
    }

    private void handleDeleteCourier(Courier courier) {
        System.out.println("Delete courier: " + courier.getName());
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Courier");
        alert.setHeaderText("Delete Courier Confirmation");
        alert.setContentText("Are you sure you want to delete " + courier.getName() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                allCouriers.remove(courier);
                calculateTotalPages();

                // Adjust current page if necessary
                if (currentPage > totalPages && totalPages > 0) {
                    currentPage = totalPages;
                }

                updatePagination();
                loadCurrentPageData();
                System.out.println("Courier deleted: " + courier.getName());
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

    private void showAddCourierDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Courier");
        dialog.setHeaderText("Enter courier information");

        // Create form fields
        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");

        ComboBox<String> genderComboBox = new ComboBox<>();
        genderComboBox.getItems().addAll("Man", "Woman");
        genderComboBox.setPromptText("Select Gender");

        DatePicker dateOfBirthPicker = new DatePicker();
        dateOfBirthPicker.setPromptText("Date of Birth");

        // Create form layout
        javafx.scene.layout.VBox formLayout = new javafx.scene.layout.VBox(10);
        formLayout.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Gender:"), genderComboBox,
                new Label("Date of Birth:"), dateOfBirthPicker
        );
        formLayout.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(formLayout);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String name = nameField.getText();
                String gender = genderComboBox.getValue();
                LocalDate dateOfBirth = dateOfBirthPicker.getValue();

                if (name != null && !name.trim().isEmpty() &&
                        gender != null && dateOfBirth != null) {

                    String formattedDate = dateOfBirth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    Courier newCourier = new Courier("default_photo.jpg", name, gender, formattedDate);
                    allCouriers.add(newCourier);

                    calculateTotalPages();
                    updatePagination();
                    loadCurrentPageData();

                    System.out.println("New courier added: " + name);
                }
            }
        });
    }

    private void showEditCourierDialog(Courier courier) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Courier");
        dialog.setHeaderText("Edit courier information");

        // Create form fields with current values
        TextField nameField = new TextField(courier.getName());

        ComboBox<String> genderComboBox = new ComboBox<>();
        genderComboBox.getItems().addAll("Man", "Woman");
        genderComboBox.setValue(courier.getGender());

        DatePicker dateOfBirthPicker = new DatePicker();
        // Parse the current date (assuming YYYY-MM-DD format)
        try {
            if (!courier.getDateOfBirth().equals("YYYY-MM-DD")) {
                dateOfBirthPicker.setValue(LocalDate.parse(courier.getDateOfBirth()));
            }
        } catch (Exception e) {
            // Handle parsing error
        }

        // Create form layout
        javafx.scene.layout.VBox formLayout = new javafx.scene.layout.VBox(10);
        formLayout.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Gender:"), genderComboBox,
                new Label("Date of Birth:"), dateOfBirthPicker
        );
        formLayout.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(formLayout);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String name = nameField.getText();
                String gender = genderComboBox.getValue();
                LocalDate dateOfBirth = dateOfBirthPicker.getValue();

                if (name != null && !name.trim().isEmpty() &&
                        gender != null && dateOfBirth != null) {

                    courier.setName(name);
                    courier.setGender(gender);
                    courier.setDateOfBirth(dateOfBirth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

                    courierTable.refresh();
                    System.out.println("Courier updated: " + name);
                }
            }
        });
    }

    // Inner class for Courier data model
    public static class Courier {
        private SimpleStringProperty photo;
        private SimpleStringProperty name;
        private SimpleStringProperty gender;
        private SimpleStringProperty dateOfBirth;

        public Courier(String photo, String name, String gender, String dateOfBirth) {
            this.photo = new SimpleStringProperty(photo);
            this.name = new SimpleStringProperty(name);
            this.gender = new SimpleStringProperty(gender);
            this.dateOfBirth = new SimpleStringProperty(dateOfBirth);
        }

        // Getters
        public String getPhoto() { return photo.get(); }
        public String getName() { return name.get(); }
        public String getGender() { return gender.get(); }
        public String getDateOfBirth() { return dateOfBirth.get(); }

        // Setters
        public void setPhoto(String photo) { this.photo.set(photo); }
        public void setName(String name) { this.name.set(name); }
        public void setGender(String gender) { this.gender.set(gender); }
        public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth.set(dateOfBirth); }

        // Property getters (for TableView binding)
        public SimpleStringProperty photoProperty() { return photo; }
        public SimpleStringProperty nameProperty() { return name; }
        public SimpleStringProperty genderProperty() { return gender; }
        public SimpleStringProperty dateOfBirthProperty() { return dateOfBirth; }
    }
}