package com.labpro.controller;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

public class NotificationPopupController {

    @FXML
    private HBox notificationBar;

    @FXML
    private Label notificationLabel;

    @FXML
    public void initialize() {
        notificationBar.setVisible(false);
        notificationBar.setOpacity(0.0);
    }

    public void showNotification(String message) {
        notificationLabel.setText(message);
        notificationBar.setVisible(true);

        // Buat efek fade-in
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), notificationBar);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        // Buat efek fade-out setelah beberapa detik
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), notificationBar);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setDelay(Duration.seconds(3));
        fadeOut.setOnFinished(event -> notificationBar.setVisible(false)); 

        fadeIn.setOnFinished(event -> fadeOut.play());
    }

    public void showNewAssignmentNotification() {
        showNotification("Pengiriman baru ditugaskan!");
    }
}