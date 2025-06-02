package com.labpro.model;
import com.fasterxml.jackson.annotation.JsonTypeName;


@JsonTypeName("international")
public class InternationalShipment extends Shipment {
    private CustomsInfo customsInfo;

    public InternationalShipment() {
        super();
        this.customsInfo = new CustomsInfo("", "");
    }

    public InternationalShipment(String destination, String senderName, String senderTelp,
                                 String receiverName, String receiverTelp,
                                 CustomsInfo customsInfo) {
        super(destination, senderName, senderTelp, receiverName, receiverTelp);
        this.customsInfo = customsInfo;
    }

    public CustomsInfo getCustomsInfo() {
        return customsInfo;
    }
    public void setCustomsInfo(CustomsInfo customsInfo) {
        this.customsInfo = customsInfo;
    }

    public String getType() { return "international"; }
}
