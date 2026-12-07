package com.ticketyard.resale;

import java.math.BigDecimal;
import java.time.Instant;

public class ResaleListing {

    public enum Status { ACTIVE, SOLD, WITHDRAWN }

    private final String id;
    private final String ticketId;
    private final String sellerAccountId;
    private final BigDecimal askingPrice;
    private final Instant listedAt;
    private Status status = Status.ACTIVE;
    private String buyerAccountId;

    public ResaleListing(String id, String ticketId, String sellerAccountId, BigDecimal askingPrice, Instant listedAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.sellerAccountId = sellerAccountId;
        this.askingPrice = askingPrice;
        this.listedAt = listedAt;
    }

    public String getId() { return id; }
    public String getTicketId() { return ticketId; }
    public String getSellerAccountId() { return sellerAccountId; }
    public BigDecimal getAskingPrice() { return askingPrice; }
    public Instant getListedAt() { return listedAt; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getBuyerAccountId() { return buyerAccountId; }
    public void setBuyerAccountId(String buyerAccountId) { this.buyerAccountId = buyerAccountId; }
}
