package com.ticketyard.boxoffice.checkout;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutRequest(
        String checkoutId,
        String accountId,
        String paymentMethodId,
        List<SeatLine> seats,
        boolean refundProtection) {

    public record SeatLine(String seat, BigDecimal faceValue, boolean adult) {
    }
}
