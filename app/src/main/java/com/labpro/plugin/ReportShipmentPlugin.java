package com.labpro.plugin;
import com.labpro.model.Courier;
import com.labpro.model.Shipment;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ReportShipmentPlugin extends ReportPlugin<Shipment> {
    public ReportShipmentPlugin() {
        super();
    }

    @Override
    public String getName() {
        return "Generate Shipment Report";
    }

    @Override
    protected void setupGenerator(List<Shipment> data) {
        headers = Arrays.asList("Id", "Receipt Number", "Destination", "Type", "Status", "Created At", "Updated At", "Sender", "Telp Sender", "Receiver", "Telp Receiver", "Parcel List Id");
        content = new ArrayList<>();
        for (Shipment shipment : data) {
            List<String> temp = new ArrayList<>();
            temp.add(shipment.getID().toString());
            temp.add(shipment.getReceiptNumber());
            temp.add(shipment.getDestination());
            temp.add(shipment.getClass().toString());
            temp.add(shipment.getCurrStatus().getString());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            String formatted = shipment.getCreateDate().format(formatter);
            temp.add(formatted);
            formatted = shipment.getUpdateDate().format(formatter);
            temp.add(formatted);
            temp.add(shipment.getSenderName());
            temp.add(shipment.getSenderTelp());
            temp.add(shipment.getReceiverName());
            temp.add(shipment.getReceiverTelp());
            String parcelsId = shipment.getParcels().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(", "));
            temp.add(parcelsId);
            content.add(temp);
        }
    }
}
