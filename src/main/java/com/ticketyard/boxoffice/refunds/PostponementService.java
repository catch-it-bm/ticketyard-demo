package com.ticketyard.boxoffice.refunds;

import com.ticketyard.boxoffice.Order;
import com.ticketyard.common.BusinessRuleException;
import com.ticketyard.event.Event;
import com.ticketyard.event.EventRepository;
import com.ticketyard.event.EventStatus;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;

/**
 * Tickets stay valid for the new date. Buyers who cannot make it may ask for a refund for a while.
 */
@Service
public class PostponementService {

    static final Duration REFUND_WINDOW = Duration.ofDays(30);

    private final EventRepository events;
    private final Clock clock;

    public PostponementService(EventRepository events, Clock clock) {
        this.events = events;
        this.clock = clock;
    }

    public void postpone(String eventId, Instant newDoorsOpen) {
        events.get(eventId).postpone(newDoorsOpen, clock.instant());
    }

    public RefundDecision requestRefund(Order order) {
        Event event = events.get(order.getEventId());
        if (event.getStatus() != EventStatus.POSTPONED) {
            throw new BusinessRuleException("Event is not postponed");
        }
        Instant windowEnd = event.getStatusChangedAt().plus(REFUND_WINDOW);
        if (clock.instant().isAfter(windowEnd)) {
            return RefundDecision.deny("The refund window for this postponement has closed");
        }
        return RefundDecision.allow(order.ticketTotal().add(order.serviceFeeTotal()), "Postponed event");
    }
}
