package com.labpro.controller;

import com.labpro.model.Shipment;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.util.List;

public class NotificationPopup {

    public static void showNewShipmentsNotification(List<Shipment> newShipments, Stage parentStage) {
        if (newShipments == null || newShipments.isEmpty()) return;

        Platform.runLater(() -> {
            Stage notificationStage = new Stage();
            notificationStage.initModality(Modality.NONE);
            notificationStage.initStyle(StageStyle.UTILITY);
            notificationStage.initOwner(parentStage);
            notificationStage.setTitle("New Shipments Assigned");
            notificationStage.setResizable(false);
            notificationStage.setAlwaysOnTop(true);

            // Create main container
            VBox mainContainer = new VBox(15);
            mainContainer.setPadding(new Insets(20));
            mainContainer.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #4A90E2, #357ABD);" +
                            "-fx-background-radius: 10;" +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 3);"
            );

            // Header
            Label headerLabel = new Label("🔔 New Shipments Assigned!");
            headerLabel.setStyle(
                    "-fx-font-size: 18px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 0 0 10 0;"
            );

            // Count label
            Label countLabel = new Label("You have " + newShipments.size() + " new shipment(s) assigned to you:");
            countLabel.setStyle(
                    "-fx-font-size: 14px;" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 0 0 15 0;"
            );

            // Shipments list container
            VBox shipmentsContainer = new VBox(8);
            shipmentsContainer.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.9);" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 15;"
            );

            // Add shipment items (limit to first 5 to avoid too large popup)
            int displayCount = Math.min(newShipments.size(), 5);
            for (int i = 0; i < displayCount; i++) {
                Shipment shipment = newShipments.get(i);
                VBox shipmentItem = createShipmentItem(shipment);
                shipmentsContainer.getChildren().add(shipmentItem);
            }

            // If more than 5 shipments, show "and X more..."
            if (newShipments.size() > 5) {
                Label moreLabel = new Label("... and " + (newShipments.size() - 5) + " more shipment(s)");
                moreLabel.setStyle(
                        "-fx-font-size: 12px;" +
                                "-fx-text-fill: #666;" +
                                "-fx-font-style: italic;" +
                                "-fx-padding: 5 0 0 0;"
                );
                shipmentsContainer.getChildren().add(moreLabel);
            }

            // Scroll pane for shipments (in case of many items)
            ScrollPane scrollPane = new ScrollPane(shipmentsContainer);
            scrollPane.setFitToWidth(true);
            scrollPane.setMaxHeight(200);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

            // Buttons
            HBox buttonContainer = new HBox(10);
            buttonContainer.setAlignment(Pos.CENTER);

            Button okButton = new Button("OK");
            okButton.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-text-fill: #4A90E2;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;" +
                            "-fx-background-radius: 25;" +
                            "-fx-padding: 10 25;" +
                            "-fx-cursor: hand;"
            );

            Button dismissButton = new Button("Dismiss");
            dismissButton.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.3);" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 14px;" +
                            "-fx-background-radius: 25;" +
                            "-fx-padding: 10 25;" +
                            "-fx-cursor: hand;"
            );

            // Button hover effects
            okButton.setOnMouseEntered(e -> okButton.setStyle(
                    "-fx-background-color: #f0f0f0;" +
                            "-fx-text-fill: #4A90E2;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;" +
                            "-fx-background-radius: 25;" +
                            "-fx-padding: 10 25;" +
                            "-fx-cursor: hand;"
            ));

            okButton.setOnMouseExited(e -> okButton.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-text-fill: #4A90E2;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;" +
                            "-fx-background-radius: 25;" +
                            "-fx-padding: 10 25;" +
                            "-fx-cursor: hand;"
            ));

            dismissButton.setOnMouseEntered(e -> dismissButton.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.5);" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 14px;" +
                            "-fx-background-radius: 25;" +
                            "-fx-padding: 10 25;" +
                            "-fx-cursor: hand;"
            ));

            dismissButton.setOnMouseExited(e -> dismissButton.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.3);" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 14px;" +
                            "-fx-background-radius: 25;" +
                            "-fx-padding: 10 25;" +
                            "-fx-cursor: hand;"
            ));

            buttonContainer.getChildren().addAll(okButton, dismissButton);

            // Add all components to main container
            mainContainer.getChildren().addAll(headerLabel, countLabel, scrollPane, buttonContainer);

            // Button actions
            okButton.setOnAction(e -> notificationStage.close());
            dismissButton.setOnAction(e -> notificationStage.close());

            // Create scene
            Scene scene = new Scene(mainContainer);
            scene.setFill(null); // Transparent background
            notificationStage.setScene(scene);

            // Center on parent stage
            if (parentStage != null) {
                notificationStage.setX(parentStage.getX() + (parentStage.getWidth() - 400) / 2);
                notificationStage.setY(parentStage.getY() + (parentStage.getHeight() - 300) / 2);
            }

            // Show with fade in animation
            notificationStage.show();

            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), mainContainer);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();

            // Auto-close after 10 seconds if user doesn't interact
            PauseTransition autoClose = new PauseTransition(Duration.seconds(10));
            autoClose.setOnFinished(e -> {
                if (notificationStage.isShowing()) {
                    FadeTransition fadeOut = new FadeTransition(Duration.millis(300), mainContainer);
                    fadeOut.setFromValue(1.0);
                    fadeOut.setToValue(0.0);
                    fadeOut.setOnFinished(fadeEvent -> notificationStage.close());
                    fadeOut.play();
                }
            });
            autoClose.play();

            // Cancel auto-close if user interacts
            okButton.setOnMouseEntered(e -> autoClose.stop());
            dismissButton.setOnMouseEntered(e -> autoClose.stop());
        });
    }

    private static VBox createShipmentItem(Shipment shipment) {
        VBox item = new VBox(5);
        item.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 5;" +
                        "-fx-padding: 10;" +
                        "-fx-border-color: #e0e0e0;" +
                        "-fx-border-radius: 5;" +
                        "-fx-border-width: 1;"
        );

        // Shipment ID and Receipt Number
        Label idLabel = new Label("📦 Shipment #" + shipment.getID() + " (" + shipment.getReceiptNumber() + ")");
        idLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #333;"
        );

        // Destination
        Label destinationLabel = new Label("📍 Destination: " + shipment.getDestination());
        destinationLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #666;"
        );

        // Receiver
        Label receiverLabel = new Label("👤 Receiver: " + shipment.getReceiverName());
        receiverLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #666;"
        );

        // Status
        Label statusLabel = new Label("📋 Status: " + shipment.getCurrStatus().getString());
        statusLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #4A90E2;" +
                        "-fx-font-weight: bold;"
        );

        item.getChildren().addAll(idLabel, destinationLabel, receiverLabel, statusLabel);
        return item;
    }

    /**
     * Show a simple toast notification at the bottom right of the screen
     */
    public static void showToastNotification(String message, Stage parentStage) {
        Platform.runLater(() -> {
            Stage toastStage = new Stage();
            toastStage.initStyle(StageStyle.UNDECORATED);
            toastStage.initModality(Modality.NONE);
            toastStage.setAlwaysOnTop(true);

            Label toastLabel = new Label(message);
            toastLabel.setStyle(
                    "-fx-background-color: rgba(74, 144, 226, 0.9);" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 15 20;" +
                            "-fx-background-radius: 10;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;"
            );

            Scene toastScene = new Scene(toastLabel);
            toastScene.setFill(null);
            toastStage.setScene(toastScene);

            // Position at bottom right
            toastStage.setX(javafx.stage.Screen.getPrimary().getVisualBounds().getWidth() - 300);
            toastStage.setY(javafx.stage.Screen.getPrimary().getVisualBounds().getHeight() - 100);

            toastStage.show();

            // Fade in
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), toastLabel);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();

            // Auto close after 3 seconds
            PauseTransition pause = new PauseTransition(Duration.seconds(3));
            pause.setOnFinished(e -> {
                FadeTransition fadeOut = new FadeTransition(Duration.millis(300), toastLabel);
                fadeOut.setFromValue(1.0);
                fadeOut.setToValue(0.0);
                fadeOut.setOnFinished(fadeEvent -> toastStage.close());
                fadeOut.play();
            });
            pause.play();
        });
    }
}