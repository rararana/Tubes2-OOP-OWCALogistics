package com.labpro.model;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.labpro.enums.Status;

import java.time.LocalDateTime;
import java.util.HashMap;


@JsonTypeName("international")
public class InternationalShipment extends Shipment {
    private CustomsInfo customsInfo;

    public InternationalShipment() {
        super();
        this.customsInfo = new CustomsInfo("", "");
    }

    public InternationalShipment(String destination, String senderName, String senderTelp, String receiverName, String receiverTelp, CustomsInfo customsInfo) {
        super(destination, senderName, senderTelp, receiverName, receiverTelp);
        this.type = "international";
        this.customsInfo = customsInfo;

        // Initialize logs properly to avoid null keys
        this.logs = new HashMap<>();
        this.logs.put(Status.WaitingConfirm, LocalDateTime.now());
        this.currStatus = Status.WaitingConfirm;
    }

    public CustomsInfo getCustomsInfo() {
        return customsInfo;
    }
    public void setCustomsInfo(CustomsInfo customsInfo) {
        this.customsInfo = customsInfo;
    }

    public String getType() { return "international"; }
}
