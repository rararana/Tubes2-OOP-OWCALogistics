package com.labpro.plugin;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.labpro.model.Courier;
import com.labpro.model.Shipment;
import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class ReportPlugin<T> extends Button implements Plugin {
     protected List<List<String>> content;
     protected List<String> headers;
     private Supplier<List<T>> dataSupplier; // to trigger main app

     public ReportPlugin() {
         this.setText("Generate Report");  // Set label on the actual button instance
         this.setOnAction(e -> {
            // input dialog
            Dialog<String> dialog = new Dialog<>();
            dialog.setTitle("Generate Report");
            dialog.setHeaderText("Input report filename");

            ButtonType generateButton = new ButtonType("Generate", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            dialog.getDialogPane().getButtonTypes().addAll(generateButton, cancelButton);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);

            TextField inputField = new TextField();
            inputField.setPromptText("enter report filename...");

            grid.add(new Label("Filename:"), 0, 0);
            grid.add(inputField, 1, 0);

            dialog.getDialogPane().setContent(grid);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == generateButton) {
                    return inputField.getText();
                }
                return null;
            });

            // show the dialog and capture the result
            Optional<String> result = dialog.showAndWait();
            result.ifPresent(name -> {
                String filePath = "output/".concat(name).concat(".pdf");
                if (dataSupplier != null) {
                    List<T> data = dataSupplier.get();
                    setupGenerator(data);

                    Task<Void> reportTask = new Task<Void>() {
                        @Override
                        protected Void call() {
                            generateReport(filePath);
                            return null;
                        }

                        @Override
                        protected void succeeded() {
                            super.succeeded();
                            System.out.println("Report generation completed successfully.");
                            // optionally update UI here. add notification if done
                        }

                        @Override
                        protected void failed() {
                            super.failed();
                            getException().printStackTrace();
                        }
                    };

                    // run task in background thread
                    new Thread(reportTask).start();
                } else {
                    System.err.println("Data supplier not set.");
                }
            });
        } );
    }

    public void setDataSupplier(Supplier<List<T>> dataSupplier) {
        this.dataSupplier = dataSupplier;
    }

     public String getName() {
         return "Generate Report";
     }

     @Override
     public Node getWidget() {
         return this; // get the generate report button
     }

     protected abstract void setupGenerator(List<T> data);

     private void generateReport(String filename) {
         try {
             Document doc = new Document(PageSize.A4.rotate());
             PdfWriter.getInstance(doc, Files.newOutputStream(Paths.get(filename)));
             doc.open();
            
             // Add title document
             Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.BLACK);
             Paragraph title = new Paragraph("Delivora Report", titleFont);
             title.setAlignment(Element.ALIGN_CENTER);
             title.setSpacingAfter(20);
             doc.add(title);

             // Add subTitle
             Font subTitleFont = new Font(Font.FontFamily.HELVETICA, 9);
             LocalDateTime now = LocalDateTime.now();
             DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
             String formatted = now.format(formatter);
             Paragraph subTitle = new Paragraph("This report is created on ".concat(formatted), subTitleFont);
             subTitle.setAlignment(Element.ALIGN_CENTER);
             subTitle.setSpacingAfter(20);
             doc.add(subTitle);

             // Add content as table
             int cols = content.get(0).size();
             PdfPTable table = new PdfPTable(cols);
             table.setWidthPercentage(100);
             table.setSpacingBefore(10f);
             // table.setSpacingAfter(10f);

             // Header style
             Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE);
             BaseColor headerColor = new BaseColor(0, 121, 182);

             for (String header : headers) {
                 PdfPCell headerCell = new PdfPCell(new Phrase(header, headerFont));
                 headerCell.setBackgroundColor(headerColor);
                 headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                 headerCell.setPadding(8);
                 table.addCell(headerCell);
             }

             // Content
             Font contentFont = new Font(Font.FontFamily.HELVETICA, 11);
             for (List<String> row : content) {
                 for (String val : row) {
                     PdfPCell cell = new PdfPCell(new Phrase(val, contentFont));
                     cell.setPadding(8);
                     table.addCell(cell);
                 }
             }

             doc.add(table);
             doc.close();

             System.out.println("PDF successfully generated at " + filename);

         } catch (Exception e) {
             e.printStackTrace();
         }
     }
}
