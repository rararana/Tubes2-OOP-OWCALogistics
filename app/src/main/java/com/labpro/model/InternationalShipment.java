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
}
