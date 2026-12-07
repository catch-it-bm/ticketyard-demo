package com.ticketyard.boxoffice.checkout;

import java.time.Instant;
import java.util.List;

public record SeatHold(String checkoutId, String eventId, List<String> seats, Instant expiresAt) {

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }
}
