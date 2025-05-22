package com.labpro.model;

import com.labpro.enums.Status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class InternationalShipment extends Shipment {
    public InternationalShipment(){
        super();
    }

    // constructor for system (new shipment)
    public InternationalShipment(String destination, String senderName, String senderTelp, String receiverName, String receiverTelp) {
        super(destination, senderName, senderTelp, receiverName, receiverTelp);
    }

    // constructor from file
    public InternationalShipment(int IDS, String destination, Status status, LocalDateTime createDate, LocalDateTime updateDate,
                            String senderName, String senderTelp, String receiverName, String receiverTelp, int IDC,
                            Map<Status,LocalDateTime> logs, List<String> parcels) {
        super(IDS, destination, status, createDate, updateDate, senderName, senderTelp, receiverName, receiverTelp, IDC, logs, parcels);
    }
}
