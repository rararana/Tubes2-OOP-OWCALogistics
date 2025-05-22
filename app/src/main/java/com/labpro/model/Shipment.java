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
    protected static int historyCountShipment = 0;
    protected Integer ids;
    protected String destination;
    protected Status currStatus;
    protected Queue<Status> remainingStatus; // remaining status (queue)
    protected LocalDateTime createDate;
    protected LocalDateTime updateDate;
    protected String senderName;
    protected String senderTelp;
    protected String receiverName;
    protected String receiverTelp;
    protected int idc;
    protected Map<Status, LocalDateTime> logs;
    protected List<String> parcels;

    public Shipment(){}

    // constructor for system (new shipment)
    public Shipment(String destination, String senderName, String senderTelp, String receiverName, String receiverTelp) {
        historyCountShipment++;
        this.ids = historyCountShipment;
        this.destination = destination;
        this.senderName = senderName;
        this.senderTelp = senderTelp;
        this.receiverName = receiverName;
        this.receiverTelp = receiverTelp;
        this.createDate = LocalDateTime.now(); // create date adalah waktu sekarang
        this.updateDate = this.createDate; // update date = create date
        this.logs = new HashMap<>();
        this.parcels = new ArrayList<>();
        remainingStatus = new LinkedList<>(Arrays.asList(Status.values())); // copy enums of status ke remaining status
        updateStatus(); // otomatis add log waiting confirm
        // idc default is null
    }

    // constructor from file
    public Shipment(int IDS, String destination, Status status, LocalDateTime createDate, LocalDateTime updateDate,
                    String senderName, String senderTelp, String receiverName, String receiverTelp, int IDC,
                    Map<Status,LocalDateTime> logs, List<String> parcels
                    ) {
        this.ids = IDS;
        this.destination = destination;
        this.currStatus = status;
        this.createDate = createDate;
        this.updateDate = updateDate;
        this.senderName = senderName;
        this.senderTelp = senderTelp;
        this.receiverName = receiverName;
        this.receiverTelp = receiverTelp;
        this.idc = IDC;
        this.logs = new HashMap<>(logs);
        this.parcels = new ArrayList<>(parcels);
        this.remainingStatus = new LinkedList<>(Arrays.asList(Status.values()));
        // dequeue status sampai cur status hilang dari remaining status
        while (!remainingStatus.isEmpty()) {
            if (remainingStatus.peek().equals(currStatus)) {
                remainingStatus.poll();
                break;
            }
            remainingStatus.poll();
        }
    }

    public Integer getID() {
        return this.ids;
    }

    public String getDestination() {
        return this.destination;
    }

    public Status getStatus() {
        return this.currStatus;
    }

    public LocalDateTime getCreateDate() {
        return this.createDate;
    }

    public LocalDateTime getUpdateDate() {
        return this.updateDate;
    }

    public String getSenderName() {
        return this.senderName;
    }

    public String getSenderTelp() {
        return this.senderTelp;
    }

    public String getReceiverName() {
        return this.receiverName;
    }

    public String getReceiverTelp() {
        return this.receiverTelp;
    }

    public int getIDC() {
        return this.idc;
    }

    public List<String> getIDParcels() { //add id parcel
        return this.parcels;
    }

    public Map<Status, LocalDateTime> getLogs() {
        return this.logs;
    }

    public Queue<Status> getRemainingStatus() {
        return this.remainingStatus;
    }

    public void setUpdateDate() {
        this.updateDate = LocalDateTime.now();
    }

    public void setDestination(String newDest) {
        this.destination = newDest;
        setUpdateDate();
    }

    // set status gabisa rewind/balik -- masi ditanya di QnA apkh mode kurir ja atau admin jga
    public void updateStatus() {
        this.currStatus = remainingStatus.poll();
        logs.put(currStatus, LocalDateTime.now());
        setUpdateDate();
    }

    public void setSenderName(String newSenderName) {
        this.senderName = newSenderName;
        setUpdateDate();
    }

    public void setSenderTelp(String newSenderTelp) {
        this.senderTelp = newSenderTelp;
        setUpdateDate();
    }

    public void setReceiverName(String newReceiverName) {
        this.receiverName = newReceiverName;
        setUpdateDate();
    }

    public void setReceiverTelp(String newReceiverTelp) {
        this.receiverTelp = newReceiverTelp;
        setUpdateDate();
    }

    public void addIDParcel(String idParcel) {
        parcels.add(idParcel);
        setUpdateDate();
    }

    public void setIIDCourier(int idCourier) {
        this.idc = idCourier;
        assert remainingStatus.peek() != null;
        if (remainingStatus.peek().equals(Status.Proceed)) {
            updateStatus(); // klo dia pertama kali assign kurir (otw ke proceed), update status
            return;
        }
        // klo dia ganti kurir di tengah2
        this.currStatus = Status.Proceed; // ketika assign ID courier baru, update log aja
        logs.put(currStatus, LocalDateTime.now());
        setUpdateDate();
    }

    public void setHistoryCountShipment(int num) {
        historyCountShipment = num;
    }
}
