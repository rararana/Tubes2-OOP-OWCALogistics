package com.labpro.plugin;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEvent;
import com.itextpdf.text.pdf.PdfWriter;
import com.labpro.model.Courier;
import com.labpro.model.Shipment;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.text.Text;

import java.io.FileOutputStream;
import java.lang.ref.PhantomReference;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GenerateReport<T> implements Plugin {
    // private String filename;
    // private List<List<String>> content;
    // private List<String> headers;

    // public String getName() {
    //     return "Generate Report";
    // }

    // @Override
    // public Node getWidget() {
    //     return new Label("Generate Report Plugin");
    // }

    // public GenerateReport(String filename, List<T> data) {
    //     this.filename = "output/".concat(filename).concat(".pdf");
    //     content = new ArrayList<>();
    //     if (data.get(0) instanceof Courier) {
    //         headers = Arrays.asList("Name", "Gender", "Date of Birth");
    //         for (T item : data) {
    //             Courier c = (Courier) item;
    //             List<String> temp = new ArrayList<>();
    //             temp.add(c.getCourierName());
    //             temp.add(c.getGender().getString());
    //             temp.add(c.getBirthDate().toString());
    //             content.add(temp);
    //         }
    //     } else if (data.get(0) instanceof Shipment) {
    //         headers = Arrays.asList("Id", "Receipt Number", "Destination", "Type", "Status", "Created At", "Updated At", "Sender", "Telp Sender", "Receiver", "Telp Receiver", "Parcel List Id");
    //         for (T item : data) {
    //             Shipment s = (Shipment) item;
    //             List<String> temp = new ArrayList<>();
    //             temp.add(s.getID().toString());
    //             temp.add(s.getReceiptNumber());
    //             temp.add(s.getDestination());
    //             temp.add(s.getClass().toString());
    //             temp.add(s.getCurrStatus().getString());
    //             temp.add(s.getCreateDate().toString());
    //             temp.add(s.getUpdateDate().toString());
    //             temp.add(s.getSenderName());
    //             temp.add(s.getSenderTelp());
    //             temp.add(s.getReceiverName());
    //             temp.add(s.getReceiverTelp());
    //             String parcelsId = s.getParcels().stream()
    //                                     .map(String::valueOf)
    //                                     .collect(Collectors.joining(", "));
    //             temp.add(parcelsId);
    //             content.add(temp);
    //         }
    //     } else {
    //         System.out.println("Report not provided.");
    //     }
    // }

    // public void execute() {
    //     generateReport(filename, content);
    // }

    // private void generateReport(String filename, List<List<String>> content) {
    //     try {
    //         Document doc = new Document(PageSize.A4.rotate());
    //         PdfWriter.getInstance(doc, Files.newOutputStream(Paths.get(filename)));
    //         doc.open();
            
    //         // Add title document
    //         Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.BLACK);
    //         Paragraph title = new Paragraph("Delivora Report", titleFont);
    //         title.setAlignment(Element.ALIGN_CENTER);
    //         title.setSpacingAfter(20);
    //         doc.add(title);

    //         // Add subTitle
    //         Font subTitleFont = new Font(Font.FontFamily.HELVETICA, 9);
    //         LocalDateTime now = LocalDateTime.now();
    //         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    //         String formatted = now.format(formatter);
    //         Paragraph subTitle = new Paragraph("This report is created on ".concat(formatted), subTitleFont);
    //         subTitle.setAlignment(Element.ALIGN_CENTER);
    //         subTitle.setSpacingAfter(20);
    //         doc.add(subTitle);

    //         // Add content as table
    //         int cols = content.get(0).size();
    //         PdfPTable table = new PdfPTable(cols);
    //         table.setWidthPercentage(100);
    //         table.setSpacingBefore(10f);
    //         // table.setSpacingAfter(10f);

    //         // Header style
    //         Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE);
    //         BaseColor headerColor = new BaseColor(0, 121, 182);

    //         for (String header : headers) {
    //             PdfPCell headerCell = new PdfPCell(new Phrase(header, headerFont));
    //             headerCell.setBackgroundColor(headerColor);
    //             headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
    //             headerCell.setPadding(8);
    //             table.addCell(headerCell);
    //         }

    //         // Content
    //         Font contentFont = new Font(Font.FontFamily.HELVETICA, 11);
    //         for (List<String> row : content) {
    //             for (String val : row) {
    //                 PdfPCell cell = new PdfPCell(new Phrase(val, contentFont));
    //                 cell.setPadding(8);
    //                 table.addCell(cell);
    //             }
    //         }

    //         doc.add(table);
    //         doc.close();

    //         System.out.println("PDF successfully generated at " + filename);

    //     } catch (Exception e) {
    //         e.printStackTrace();
    //     }
    // }
}
