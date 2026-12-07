package com.ticketyard.boxoffice.refunds;

import java.math.BigDecimal;

public record RefundDecision(boolean allowed, BigDecimal amount, String reason) {

    public static RefundDecision deny(String reason) {
        return new RefundDecision(false, BigDecimal.ZERO, reason);
    }

    public static RefundDecision allow(BigDecimal amount, String reason) {
        return new RefundDecision(true, amount, reason);
    }
}
