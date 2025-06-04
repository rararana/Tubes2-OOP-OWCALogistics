package com.labpro;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Popup;
import javafx.stage.Stage;

public class ConfirmationBox {
    static private boolean answer;

    public static boolean display(String message, String yesAnswer, String noAnswer) {
        Stage window = new Stage();
        window.initModality(Modality.APPLICATION_MODAL);
        window.setMinHeight(250);
        window.setMinWidth(500);

        Label label = new Label(message);
        Button yesButton = new Button(yesAnswer);
        yesButton.setOnAction(e -> {
            answer = true;
            window.close();
        });
        Button noButton = new Button(noAnswer);
        noButton.setOnAction(e -> {
            answer = false;
            window.close();
        });

        VBox layout = new VBox(50);
        layout.getChildren().addAll(label, yesButton, noButton);
        layout. setAlignment(Pos.CENTER);

        Scene scene = new Scene(layout, 500, 250);
        window.setScene(scene);
        window.showAndWait();

        return answer;
    }
}
