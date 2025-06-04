package com.labpro.util;

// Ensure these imports are correct and available from your Maven dependencies
import com.github.sarxos.webcam.Webcam;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.image.PixelWriter;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.awt.image.BufferedImage; // This is from AWT, not Swing. It's fine for Webcam-Capture.
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BarcodeScannerUtil {

    private Webcam webcam;
    private boolean isScanning = false;
    private final ExecutorService cameraExecutor = Executors.newSingleThreadExecutor();
    private final Map<String, String> barcodeTypeMap;

    public BarcodeScannerUtil(Map<String, String> barcodeTypeMap) {
        this.barcodeTypeMap = barcodeTypeMap;
    }

    public void startScanning(TextField lengthField, TextField widthField, TextField heightField, TextField weightField, ComboBox<String> typeComboBox) {
        if (isScanning) {
            System.out.println("Already scanning...");
            return;
        }

        webcam = Webcam.getDefault();
        if (webcam == null) {
            showAlert(Alert.AlertType.ERROR, "Camera Error", "No webcam found.", "Please ensure a webcam is connected and accessible.");
            return;
        }

        try {
            webcam.open();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Camera Error", "Failed to open camera.", "Please ensure no other application is using the camera and try again. Error: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        isScanning = true;
        Stage cameraStage = new Stage();
        cameraStage.setTitle("Scan Barcode");

        ImageView cameraView = new ImageView();
        cameraView.setPreserveRatio(true);
        cameraView.setFitWidth(640);
        cameraView.setFitHeight(480);

        VBox cameraLayout = new VBox(cameraView);
        cameraLayout.setAlignment(javafx.geometry.Pos.CENTER);
        Scene cameraScene = new Scene(cameraLayout, 640, 480);
        cameraStage.setScene(cameraScene);
        cameraStage.show();

        AtomicReference<String> scannedCode = new AtomicReference<>(null);

        cameraExecutor.execute(() -> {
            while (isScanning && scannedCode.get() == null) {
                try {
                    BufferedImage image = webcam.getImage();
                    if (image != null) {
                        Platform.runLater(() -> {
                            // This is the key: converting BufferedImage to WritableImage manually
                            WritableImage fxImage = convertToFxImage(image);
                            cameraView.setImage(fxImage);
                        });

                        if (image.getWidth() > 0 && image.getHeight() > 0) {
                            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
                            try {
                                Result result = new MultiFormatReader().decode(bitmap);
                                String code = result.getText();
                                scannedCode.set(code);
                                System.out.println("Barcode scanned: " + code);
                                Platform.runLater(() -> {
                                    parseAndFillFields(code, lengthField, widthField, heightField, weightField, typeComboBox);
                                    stopScanning();
                                    cameraStage.close();
                                });
                            } catch (NotFoundException e) {
                                // Barcode not found in this frame, continue scanning
                            }
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error during barcode scanning loop: " + e.getMessage());
                    e.printStackTrace();
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Scanning Error", "An error occurred during scanning.", "Please try again. Error: " + e.getMessage());
                        stopScanning();
                        cameraStage.close();
                    });
                }

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("Camera scanning thread interrupted.");
                    break;
                }
            }
        });

        cameraStage.setOnCloseRequest(event -> {
            stopScanning();
        });
    }

    private void stopScanning() {
        isScanning = false;
        if (webcam != null && webcam.isOpen()) {
            webcam.close();
        }
        cameraExecutor.shutdownNow();
    }

    /**
     * Converts a BufferedImage to a JavaFX WritableImage using pixel-by-pixel transfer.
     * This method ensures no dependency on javafx.embed.swing.SwingFXUtils.
     *
     * @param bImage The BufferedImage to convert.
     * @return A WritableImage containing the converted image, or null if input is null.
     */
    private WritableImage convertToFxImage(BufferedImage bImage) {
        if (bImage == null) {
            return null;
        }

        WritableImage writableImage = new WritableImage(bImage.getWidth(), bImage.getHeight());
        PixelWriter pw = writableImage.getPixelWriter();

        // This loop iterates through each pixel and sets its ARGB value.
        // It's a universally compatible method for converting BufferedImage to WritableImage
        // without relying on specific BufferedImage types or JavaFX versions of PixelFormat.setPixels overloads.
        for (int y = 0; y < bImage.getHeight(); y++) {
            for (int x = 0; x < bImage.getWidth(); x++) {
                pw.setArgb(x, y, bImage.getRGB(x, y));
            }
        }
        return writableImage;
    }

    private void parseAndFillFields(String barcode, TextField lengthField, TextField widthField, TextField heightField, TextField weightField, ComboBox<String> typeComboBox) {
        Pattern pattern = Pattern.compile("^(\\d{3})(\\d{3})(\\d{3})(\\d{4})([a-zA-Z]{3})$");
        Matcher matcher = pattern.matcher(barcode);

        if (matcher.matches()) {
            try {
                double length = Double.parseDouble(matcher.group(1));
                double width = Double.parseDouble(matcher.group(2));
                double height = Double.parseDouble(matcher.group(3));
                double weight = Double.parseDouble(matcher.group(4));
                String typeCode = matcher.group(5);

                Platform.runLater(() -> {
                    lengthField.setText(String.valueOf(length));
                    widthField.setText(String.valueOf(width));
                    heightField.setText(String.valueOf(height));
                    weightField.setText(String.valueOf(weight));
                    String fullType = barcodeTypeMap.get(typeCode.toLowerCase());
                    if (fullType != null) {
                        typeComboBox.setValue(fullType);
                    } else {
                        showAlert(Alert.AlertType.WARNING, "Unknown Type", "Barcode type code not recognized.", "The type code '" + typeCode + "' from the barcode is not in the defined map. Please select manually.");
                        typeComboBox.setValue(null);
                    }
                });

            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Parsing Error", "Invalid number format in barcode.", "Could not parse numeric values from the barcode: " + barcode);
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Invalid Barcode Format", "The scanned barcode format is incorrect.", "Expected format: LLLWWWWHHHWWWWTTT (e.g., 1000502001234ele). Scanned: " + barcode);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}