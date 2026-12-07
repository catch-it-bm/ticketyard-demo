package com.ticketyard.boxoffice;

import java.math.BigDecimal;

public class Ticket {

    private final String id;
    private final String eventId;
    private final String seat;
    private final BigDecimal faceValue;
    private final BigDecimal serviceFee;
    private String ownerAccountId;
    private String barcode;
    private boolean adult = true;

    public Ticket(String id, String eventId, String seat, BigDecimal faceValue, BigDecimal serviceFee,
                  String ownerAccountId, String barcode) {
        this.id = id;
        this.eventId = eventId;
        this.seat = seat;
        this.faceValue = faceValue;
        this.serviceFee = serviceFee;
        this.ownerAccountId = ownerAccountId;
        this.barcode = barcode;
    }

    public String getId() { return id; }
    public String getEventId() { return eventId; }
    public String getSeat() { return seat; }
    public BigDecimal getFaceValue() { return faceValue; }
    public BigDecimal getServiceFee() { return serviceFee; }
    public String getOwnerAccountId() { return ownerAccountId; }
    public void setOwnerAccountId(String ownerAccountId) { this.ownerAccountId = ownerAccountId; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public boolean isAdult() { return adult; }
    public void setAdult(boolean adult) { this.adult = adult; }
}
