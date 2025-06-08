package com.labpro.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.labpro.base.Identifiable;
import com.labpro.enums.Status;
import com.labpro.util.CombinedMapDeserializer;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type",// this field in JSON determines the subtype
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = DomesticShipment.class, name = "domestic"),
        @JsonSubTypes.Type(value = InternationalShipment.class, name = "international")
})

public class Shipment implements Identifiable<Integer> {
    protected Integer id;
    protected String destination;
    protected String receiptNumber;

    @JacksonXmlProperty(isAttribute = true)
    protected Status currStatus;

    @JacksonXmlElementWrapper(localName="remainingStatus")
    @JacksonXmlProperty(localName="remainingStatus")
    protected Queue<Status> remainingStatus; // remaining currStatus (queue)

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JacksonXmlProperty(localName = "createDate")
    protected LocalDateTime createDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JacksonXmlProperty(localName = "updateDate")
    protected LocalDateTime updateDate;

    // --- BARU DITAMBAHKAN UNTUK NOTIFIKASI ---
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JacksonXmlProperty(localName = "assignmentDate")
    protected LocalDateTime assignmentDate; // Tanggal dan waktu pengiriman di-assign ke kurir
    // ----------------------------------------

    protected String senderName;
    protected String senderTelp;
    protected String receiverName;
    protected String receiverTelp;
    protected int idc; // ID kurir yang di-assign

    @JacksonXmlElementWrapper(localName="logs")
    @JacksonXmlProperty(localName="status")
    @JsonDeserialize(using = CombinedMapDeserializer.class)
    protected Map<Status, LocalDateTime> logs;

    @JacksonXmlElementWrapper(localName="parcels")
    @JacksonXmlProperty(localName="parcel")
    protected List<Integer> parcels;
    

    @JacksonXmlProperty(isAttribute = true, localName = "type")
    protected String type;

    public Shipment(){}

    // constructor for system (new shipment)
    protected Shipment(String destination, String senderName, String senderTelp, String receiverName, String receiverTelp) {
        this.destination = destination;
        this.senderName = senderName;
        this.senderTelp = senderTelp;
        this.receiverName = receiverName;
        this.receiverTelp = receiverTelp;
        this.createDate = LocalDateTime.now();
        this.updateDate = LocalDateTime.now();
        this.logs = new HashMap<>();
        this.parcels = new ArrayList<>();
        this.remainingStatus = new LinkedList<>(Arrays.asList(Status.values())); // copy enums of currStatus ke remaining currStatus
        this.currStatus = Status.WaitingConfirm; // Set directly instead of calling updateCurrStatus
        this.logs.put(this.currStatus, LocalDateTime.now());

        // Remove the first status from remaining since it's now current
        this.remainingStatus.poll();
        this.assignmentDate = null; // Awalnya belum di-assign ke kurir
    }

    // --- BARU DITAMBAHKAN UNTUK NOTIFIKASI ---
    public LocalDateTime getAssignmentDate() {
        return assignmentDate;
    }

    public void setAssignmentDate(LocalDateTime assignmentDate) {
        this.assignmentDate = assignmentDate;
    }
    // ----------------------------------------

    public void setID(Integer newID) { this.id = newID; }
    public Integer getID() {
        return this.id;
    }

    public String getDestination() {
        return this.destination;
    }
    public void setDestination(String newDest) { this.destination = newDest;}
    public void updateDestination(String newDest) {
        this.destination = newDest;
        setUpdateDate();
    }

    public String getReceiptNumber() {return this.receiptNumber;}
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    public void updateReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
        setUpdateDate();
    }

    public Status getCurrStatus() {
        return this.currStatus;
    }
    public void setCurrStatus(Status newStatus) { this.currStatus = newStatus; }
    // set currStatus gabisa rewind/balik -- masi ditanya di QnA apkh mode kurir ja atau admin jga
    public void updateCurrStatus() {
        if (!remainingStatus.isEmpty()) {
            Status nextStatus = remainingStatus.poll();
            this.currStatus = nextStatus;
            this.logs.put(this.currStatus, LocalDateTime.now());
            setUpdateDate();
            System.out.println("Status updated to: " + this.currStatus);
        } else {
            System.out.println("No more statuses to update to");
        }
    }

    public boolean canUpdateStatus (Status newStatus){
        if (remainingStatus.contains(newStatus)){
            return true;
        } else {
            return false;
        }
    }

    public Queue<Status> getRemainingStatus() { return this.remainingStatus; }
    public void setRemainingStatus(Queue<Status> remainingStatus) { this.remainingStatus = remainingStatus; }

    public LocalDateTime getCreateDate() {
        return this.createDate;
    }
    public LocalDateTime getUpdateDate() {
        return this.updateDate;
    }

    public String getSenderName() { return this.senderName; }
    public void setSenderName(String newSenderName) { this.senderName = newSenderName; }
    public void updateSenderName(String newSenderName) {
        this.senderName = newSenderName;
        setUpdateDate();
    }

    public String getSenderTelp() {
        return this.senderTelp;
    }
    public void setSenderTelp(String newSenderTelp) { this.senderTelp = newSenderTelp; }
    public void updateSenderTelp(String newSenderTelp) {
        this.senderTelp = newSenderTelp;
        setUpdateDate();
    }

    public String getReceiverName() {
        return this.receiverName;
    }
    public void setReceiverName(String newReceiverName) { this.receiverName = newReceiverName; }
    public void updateReceiverName(String newReceiverName) {
        this.receiverName = newReceiverName;
        setUpdateDate();
    }

    public String getReceiverTelp() {
        return this.receiverTelp;
    }
    public void setReceiverTelp(String newReceiverTelp) { this.receiverTelp = newReceiverTelp; }
    public void updateReceiverTelp(String newReceiverTelp) {
        this.receiverTelp = newReceiverTelp;
        setUpdateDate();
    }

    public List<Integer> getParcels() { return this.parcels; }
    public void addIDParcel(Integer idParcel) {
        parcels.add(idParcel);
        setUpdateDate();
    }

    public Map<Status, LocalDateTime> getLogs() {
        if (logs == null) {
            logs = new HashMap<>();
        }
        logs.entrySet().removeIf(entry -> entry.getKey() == null || entry.getValue() == null);
        return logs;
    }

    public void setLogs(Map<Status, LocalDateTime> logs) {
        if (logs == null) {
            this.logs = new HashMap<>();
        } else {
            this.logs = new HashMap<>();
            logs.entrySet().stream()
                    .filter(entry -> entry.getKey() != null && entry.getValue() != null)
                    .forEach(entry -> this.logs.put(entry.getKey(), entry.getValue()));
        }
    }

    public void setUpdateDate() { this.updateDate = LocalDateTime.now(); }

    public void setParcels(List<Integer> parcels){ this.parcels = parcels; }

    public String getType() { return type; }

    public void setType(String type) { this.type = type; }

    public void setIdc(int newIdc) { 
        this.idc = newIdc;
        // Ketika kurir di-assign/diubah, set assignmentDate ke waktu saat ini
        this.assignmentDate = LocalDateTime.now(); 
    } 
    public int getIdc() { return this.idc; }
    public void updateIDCourier(int idCourier) {
        System.out.println("updateIDCourier called - idCourier: " + idCourier);
        this.idc = idCourier;
        this.assignmentDate = LocalDateTime.now();

        if (currStatus != null && currStatus.equals(Status.WaitingConfirm) && idCourier > 0) {
            if (remainingStatus != null && !remainingStatus.isEmpty()) {
                updateCurrStatus();
                System.out.println("Advanced status after courier assignment to: " +
                        (currStatus != null ? currStatus.toString() : "NULL"));
            }
        }

        setUpdateDate();
    }

    public String toString() {
        return id + ", " + receiptNumber + " sent by " + senderName + " " + senderTelp + " to " + receiverName + " " + receiverTelp + " - " + currStatus.toString() + " created at " + createDate.toString() + " updated at " + updateDate.toString();
    }
}