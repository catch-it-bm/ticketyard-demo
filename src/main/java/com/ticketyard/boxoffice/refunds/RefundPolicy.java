package com.ticketyard.boxoffice.refunds;

import com.ticketyard.boxoffice.Order;
import com.ticketyard.event.Event;
import com.ticketyard.event.EventStatus;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;

/**
 * Decides whether a customer may get their money back when they ask for it themselves.
 * Cancellations and postponements are handled by their own services.
 */
@Component
public class RefundPolicy {

    static final Duration PROTECTION_CLAIM_DEADLINE = Duration.ofHours(24);

    private final Clock clock;

    public RefundPolicy(Clock clock) {
        this.clock = clock;
    }

    public RefundDecision evaluateCustomerRequest(Order order, Event event) {
        if (event.getStatus() == EventStatus.CANCELLED) {
            return RefundDecision.deny("Cancelled events are refunded automatically");
        }
        if (event.getStatus() == EventStatus.POSTPONED) {
            return RefundDecision.deny("Use the postponement refund flow");
        }
        if (!order.hasRefundProtection()) {
            return RefundDecision.deny("Tickets are not refundable for events that go ahead");
        }
        Instant now = clock.instant();
        Instant lastMoment = event.getDoorsOpen().minus(PROTECTION_CLAIM_DEADLINE);
        if (now.isAfter(lastMoment)) {
            return RefundDecision.deny("Refund protection claims close 24 hours before doors open");
        }
        return RefundDecision.allow(order.ticketTotal().add(order.serviceFeeTotal()), "Refund protection claim");
    }
}
