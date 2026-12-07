package com.ticketyard.boxoffice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Order {

    public enum Status { PENDING_PAYMENT, PAID, REFUNDED, EXPIRED }

    private final String id;
    private final String accountId;
    private final String eventId;
    private final Instant createdAt;
    private final List<Ticket> tickets = new ArrayList<>();
    private Status status = Status.PENDING_PAYMENT;
    private boolean refundProtection;
    private BigDecimal refundProtectionFee = BigDecimal.ZERO;
    private String paymentMethodId;

    public Order(String id, String accountId, String eventId, Instant createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.eventId = eventId;
        this.createdAt = createdAt;
    }

    public BigDecimal ticketTotal() {
        return tickets.stream().map(Ticket::getFaceValue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal serviceFeeTotal() {
        return tickets.stream().map(Ticket::getServiceFee).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal grandTotal() {
        return ticketTotal().add(serviceFeeTotal()).add(refundProtectionFee);
    }

    public String getId() { return id; }
    public String getAccountId() { return accountId; }
    public String getEventId() { return eventId; }
    public Instant getCreatedAt() { return createdAt; }
    public List<Ticket> getTickets() { return tickets; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public boolean hasRefundProtection() { return refundProtection; }
    public BigDecimal getRefundProtectionFee() { return refundProtectionFee; }
    public void addRefundProtection(BigDecimal fee) {
        this.refundProtection = true;
        this.refundProtectionFee = fee;
    }
    public String getPaymentMethodId() { return paymentMethodId; }
    public void setPaymentMethodId(String paymentMethodId) { this.paymentMethodId = paymentMethodId; }
}
