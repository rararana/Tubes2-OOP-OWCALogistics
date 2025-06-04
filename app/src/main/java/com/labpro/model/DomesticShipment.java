package com.labpro.model;

public class DomesticShipment extends Shipment {
    public DomesticShipment(){
        super();
    }

    // constructor for system (new shipment)
    public DomesticShipment(String destination, String senderName, String senderTelp, String receiverName, String receiverTelp) {
        super(destination, senderName, senderTelp, receiverName, receiverTelp);
    }

}
