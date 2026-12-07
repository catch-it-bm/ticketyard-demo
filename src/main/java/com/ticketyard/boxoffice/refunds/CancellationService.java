package com.ticketyard.boxoffice.refunds;

import com.ticketyard.boxoffice.Order;
import com.ticketyard.boxoffice.OrderRepository;
import com.ticketyard.event.Event;
import com.ticketyard.event.EventRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Cancels an event and refunds every paid order to its original payment method.
 */
@Service
public class CancellationService {

    private static final Logger log = LoggerFactory.getLogger(CancellationService.class);
    static final Duration REFUND_SLA = Duration.ofDays(14);

    private final EventRepository events;
    private final OrderRepository orders;
    private final PaymentGateway payments;
    private final Clock clock;

    public CancellationService(EventRepository events, OrderRepository orders, PaymentGateway payments, Clock clock) {
        this.events = events;
        this.orders = orders;
        this.payments = payments;
        this.clock = clock;
    }

    public int cancel(String eventId) {
        Event event = events.get(eventId);
        Instant announcedAt = clock.instant();
        event.cancel(announcedAt);

        List<Order> paid = orders.findPaidByEvent(eventId);
        for (Order order : paid) {
            BigDecimal amount = refundAmount(order);
            payments.refund(order.getPaymentMethodId(), amount, "cancel-" + eventId + "-" + order.getId());
            order.setStatus(Order.Status.REFUNDED);
        }
        log.info("Event {} cancelled, {} orders refunded, deadline {}", eventId, paid.size(),
                announcedAt.plus(REFUND_SLA));
        return paid.size();
    }

    BigDecimal refundAmount(Order order) {
        // Refund protection fee: still being decided, not refunded for now.
        return order.ticketTotal();
    }
}
