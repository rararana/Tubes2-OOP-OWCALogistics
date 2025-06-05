package com.labpro;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import com.labpro.enums.Role;
import com.labpro.service.Authentication;
import com.labpro.service.SessionManager;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;


public class LoginController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    private Authentication auth = new Authentication();


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupButtonEffects();
        setupFieldEffects();

        usernameField.setOnAction(e -> handleLogin());
    }

    private void setupButtonEffects() {
        String originalStyle = loginButton.getStyle();
        String hoverStyle = "-fx-background-color: #629FCC; -fx-text-fill: white; -fx-background-radius: 25; -fx-font-weight: bold; -fx-font-size: 16; -fx-cursor: hand;";

        loginButton.setOnMouseEntered(e -> {
            loginButton.setStyle(hoverStyle);
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), loginButton);
            scale.setToX(1.05);
            scale.setToY(1.05);
            scale.play();
        });

        loginButton.setOnMouseExited(e -> {
            loginButton.setStyle(originalStyle);
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), loginButton);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }

    private void setupFieldEffects() {
        String focusStyle = "-fx-background-color: white; -fx-border-color: #629FCC; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10; -fx-font-size: 14;";
        String normalStyle = "-fx-background-color: #F5F5F5; -fx-border-color: transparent; -fx-background-radius: 10; -fx-border-radius: 10; -fx-font-size: 14;";

        usernameField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (isNowFocused) {
                usernameField.setStyle(focusStyle);
            } else {
                usernameField.setStyle(normalStyle);
            }
        });
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();

        errorLabel.setVisible(false);

        // Validate input
        if (username.isEmpty()) {
            showError("Please enter your username");
            usernameField.requestFocus();
            return;
        }

        if (!username.isEmpty()) {
            auth.login(username);                                   
        }

        if (!SessionManager.getInstance().isLoggedIn()) {
            Alert alert = new Alert(AlertType.NONE);
            alert.setHeaderText("Error reading user data");
            alert.show();
            return;                                  
        }

        if (!SessionManager.getInstance().isLoggedIn()) {                   
            showError("Invalid username");                                 
            usernameField.clear();
            return;
        }

        Role userRole = SessionManager.getInstance().getCurrentUser().getRole();
        if (userRole != null) {
            showSuccess();
            showSuccessPopup(userRole); // Pass user role to success popup

            // Delay navigasi untuk memberikan waktu user melihat pop-up
            javafx.concurrent.Task<Void> delayTask = new javafx.concurrent.Task<Void>() {
                @Override
                protected Void call() throws Exception {
                    Thread.sleep(1500); // Delay 1.5 detik
                    return null;
                }

                @Override
                protected void succeeded() {
                    navigateToMainApplication(userRole);
                }
            };

            new Thread(delayTask).start();
        } else {
            showError("Invalid username or password");
            usernameField.clear();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);

        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabel);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    private void showSuccess() {
        loginButton.setStyle("-fx-background-color: linear-gradient(to right, #2ecc71, #27ae60); -fx-text-fill: white; -fx-background-radius: 25; -fx-font-weight: bold; -fx-font-size: 16;");
        loginButton.setDisable(true);
    }

    // Method untuk menampilkan pop-up success dengan pesan yang disesuaikan berdasarkan role
    private void showSuccessPopup(Role userRole) {
        Alert alert = new Alert(AlertType.NONE);
        alert.setTitle("");
        alert.setHeaderText(null);

        // Buat custom content dengan ikon centang
        javafx.scene.layout.VBox content = new javafx.scene.layout.VBox();
        content.setAlignment(javafx.geometry.Pos.CENTER);
        content.setSpacing(20);
        content.setPadding(new javafx.geometry.Insets(30));

        // Ikon centang hijau (dibuat dengan CSS)
        javafx.scene.layout.StackPane checkIcon = new javafx.scene.layout.StackPane();
        checkIcon.setPrefSize(60, 60);
        checkIcon.setStyle(
                "-fx-background-color: #4CAF50; " +
                        "-fx-background-radius: 30; " +
                        "-fx-min-width: 60; " +
                        "-fx-max-width: 60; " +
                        "-fx-min-height: 60; " +
                        "-fx-max-height: 60;"
        );

        // Tanda centang (✓) sebagai text
        Label checkMark = new Label("✓");
        checkMark.setStyle(
                "-fx-text-fill: white; " +
                        "-fx-font-size: 30; " +
                        "-fx-font-weight: bold;"
        );
        checkIcon.getChildren().add(checkMark);

        // Text pesan berdasarkan role
        String welcomeMessage = "";
        switch (userRole) {
            case Admin:
                welcomeMessage = "Welcome back, Admin!";
                break;
            case Courier:
                welcomeMessage = "Welcome back, Courier!";
                break;
        }

        Label message = new Label(welcomeMessage);
        message.setStyle(
                "-fx-font-size: 18; " +
                        "-fx-text-fill: #333333; " +
                        "-fx-font-weight: normal;"
        );

        content.getChildren().addAll(checkIcon, message);

        // Set custom content ke dialog
        alert.getDialogPane().setContent(content);

        // Tambahkan button OK
        ButtonType okButtonType = new ButtonType("Okay", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().add(okButtonType);

        // Styling untuk dialog pane
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle(
                "-fx-background-color: white; " +
                        "-fx-border-color: #E0E0E0; " +
                        "-fx-border-width: 1px; " +
                        "-fx-border-radius: 15px; " +
                        "-fx-background-radius: 15px; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);"
        );

        // Styling untuk button OK
        Button okButton = (Button) alert.getDialogPane().lookupButton(okButtonType);
        if (okButton != null) {
            okButton.setStyle(
                    "-fx-background-color: #629FCC; " +
                            "-fx-text-fill: white; " +
                            "-fx-background-radius: 8px; " +
                            "-fx-font-size: 14; " +
                            "-fx-font-weight: normal; " +
                            "-fx-padding: 12 40 12 40; " +
                            "-fx-cursor: hand;"
            );

            // Hover effect untuk button
            okButton.setOnMouseEntered(e -> {
                okButton.setStyle(
                        "-fx-background-color: #5A8FB8; " +
                                "-fx-text-fill: white; " +
                                "-fx-background-radius: 8px; " +
                                "-fx-font-size: 14; " +
                                "-fx-font-weight: normal; " +
                                "-fx-padding: 12 40 12 40; " +
                                "-fx-cursor: hand;"
                );
            });

            okButton.setOnMouseExited(e -> {
                okButton.setStyle(
                        "-fx-background-color: #629FCC; " +
                                "-fx-text-fill: white; " +
                                "-fx-background-radius: 8px; " +
                                "-fx-font-size: 14; " +
                                "-fx-font-weight: normal; " +
                                "-fx-padding: 12 40 12 40; " +
                                "-fx-cursor: hand;"
                );
            });
        }

        // Set ukuran dialog
        dialogPane.setPrefSize(491, 254);

        // Tampilkan pop-up
        alert.show();

        // Auto close setelah 3 detik
        javafx.concurrent.Task<Void> autoCloseTask = new javafx.concurrent.Task<Void>() {
            @Override
            protected Void call() throws Exception {
                Thread.sleep(3000);
                return null;
            }

            @Override
            protected void succeeded() {
                if (alert.isShowing()) {
                    alert.close();
                }
            }
        };

        new Thread(autoCloseTask).start();
    }

    private void navigateToMainApplication(Role userRole) {
        try {
            String fxmlPath = "";
            String windowTitle = "";

            // Tentukan FXML file dan title berdasarkan role
            switch (userRole) {
                case Admin:
                    fxmlPath = "/fxml/overview.fxml";
                    windowTitle = "Delivora - Overview";
                    break;
                case Courier:
                    fxmlPath = "/fxml/dashboard.fxml";
                    windowTitle = "Delivora - Courier Dashboard";
                    break;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage currentStage = (Stage) loginButton.getScene().getWindow();
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double width = screenBounds.getWidth() * 0.99;
            double height = screenBounds.getHeight() * 0.96;

            Scene mainScene = new Scene(root, width, height);
            currentStage.setScene(mainScene);
            currentStage.setTitle(windowTitle);

            // Add fade transition
            FadeTransition fadeTransition = new FadeTransition(Duration.millis(500), root);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to load main application");
        }
    }
}