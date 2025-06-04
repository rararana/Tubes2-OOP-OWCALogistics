package com.labpro.model;

import com.labpro.base.Identifiable;
import com.labpro.enums.Status;
import java.time.LocalDateTime;
import java.util.*;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"  // this field in JSON determines the subtype
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = DomesticShipment.class, name = "domestic"),
        @JsonSubTypes.Type(value = InternationalShipment.class, name = "international")
})

public class Shipment implements Identifiable<Integer> {
    protected Integer id;
    protected String destination;
    protected Status currStatus;
    protected Queue<Status> remainingStatus; // remaining currStatus (queue)
    protected LocalDateTime createDate;
    protected LocalDateTime updateDate;
    protected String senderName;
    protected String senderTelp;
    protected String receiverName;
    protected String receiverTelp;
    protected int idc;
    protected Map<Status, LocalDateTime> logs;
    protected List<Integer> parcels;

    public Shipment(){}

    // constructor for system (new shipment)
    public Shipment(String destination, String senderName, String senderTelp, String receiverName, String receiverTelp) {
        this.destination = destination;
        this.senderName = senderName;
        this.senderTelp = senderTelp;
        this.receiverName = receiverName;
        this.receiverTelp = receiverTelp;
        this.createDate = LocalDateTime.now(); // create date adalah waktu sekarang
        this.updateDate = this.createDate; // update date = create date
        this.logs = new HashMap<>();
        this.parcels = new ArrayList<>();
        remainingStatus = new LinkedList<>(Arrays.asList(Status.values())); // copy enums of currStatus ke remaining currStatus
        updatecurrStatus(); // otomatis add log waiting confirm
        // idc default is null
    }

    public void setId(Integer newId) { this.id = newId; }
    public Integer getId() {
        return this.id;
    }

    public String getDestination() {
        return this.destination;
    }
    public void setDestination(String newDest) {
        this.destination = newDest;
        setUpdateDate();
    }

    public Status getCurrStatus() {
        return this.currStatus;
    }
    public void setCurrStatus(Status newStatus) { this.currStatus = newStatus; }
    // set currStatus gabisa rewind/balik -- masi ditanya di QnA apkh mode kurir ja atau admin jga
    public void updatecurrStatus() {
        this.currStatus = remainingStatus.poll();
        logs.put(currStatus, LocalDateTime.now());
        setUpdateDate();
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
    public void setSenderName(String newSenderName) {
        this.senderName = newSenderName;
        setUpdateDate();
    }

    public String getSenderTelp() {
        return this.senderTelp;
    }
    public void setSenderTelp(String newSenderTelp) {
        this.senderTelp = newSenderTelp;
        setUpdateDate();
    }

    public String getReceiverName() {
        return this.receiverName;
    }
    public void setReceiverName(String newReceiverName) {
        this.receiverName = newReceiverName;
        setUpdateDate();
    }

    public String getReceiverTelp() {
        return this.receiverTelp;
    }
    public void setReceiverTelp(String newReceiverTelp) {
        this.receiverTelp = newReceiverTelp;
        setUpdateDate();
    }

    public List<Integer> getIDParcels() { return this.parcels; }
    public void addIDParcel(Integer idParcel) {
        parcels.add(idParcel);
        setUpdateDate();
    }

    public Map<Status, LocalDateTime> getLogs() { return this.logs; }

    public void setUpdateDate() { this.updateDate = LocalDateTime.now(); }

    public void setParcels(List<Integer> parcels){ this.parcels = parcels; }

    public void setIdc(int newIdc) { this.idc = newIdc; }
    public int getIDC() { return this.idc; }
    public void setIIDCourier(int idCourier) {
        this.idc = idCourier;
        assert remainingStatus.peek() != null;
        if (remainingStatus.peek().equals(Status.Proceed)) {
            updatecurrStatus(); // klo dia pertama kali assign kurir (otw ke proceed), update currStatus
            return;
        }
        // klo dia ganti kurir di tengah2
        this.currStatus = Status.Proceed; // ketika assign ID courier baru, update log aja
        logs.put(currStatus, LocalDateTime.now());
        setUpdateDate();
    }

    public String toString() {
        return id + ", " + senderName + " " + senderTelp + " to " + receiverName + " " + receiverTelp + " - " + currStatus.toString() + " created at " + createDate.toString();
    }
}
