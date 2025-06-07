package com.labpro.model;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.labpro.enums.Status;

import java.time.LocalDateTime;
import java.util.HashMap;

@JsonTypeName("domestic")
public class DomesticShipment extends Shipment {

    public DomesticShipment(){
        super();
    }

    public DomesticShipment(String destination, String senderName, String senderTelp, String receiverName, String receiverTelp) {
        super(destination, senderName, senderTelp, receiverName, receiverTelp);
        this.type = "domestic";

        // Initialize logs properly to avoid null keys
        this.logs = new HashMap<>();
        this.logs.put(Status.WaitingConfirm, LocalDateTime.now());
        this.currStatus = Status.WaitingConfirm;
    }

    public String getType() { return "domestic"; }

}
