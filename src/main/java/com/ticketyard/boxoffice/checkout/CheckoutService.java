package com.ticketyard.boxoffice.checkout;

import com.ticketyard.boxoffice.BarcodeService;
import com.ticketyard.boxoffice.Order;
import com.ticketyard.boxoffice.OrderRepository;
import com.ticketyard.boxoffice.Ticket;
import com.ticketyard.boxoffice.TicketRepository;
import com.ticketyard.boxoffice.pricing.FeeCalculator;
import com.ticketyard.boxoffice.pricing.RefundProtectionPricing;
import com.ticketyard.common.BusinessRuleException;
import com.ticketyard.event.AgePolicy;
import com.ticketyard.event.Event;
import com.ticketyard.event.EventRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class CheckoutService {

    private final SeatHoldService seatHolds;
    private final FeeCalculator feeCalculator;
    private final RefundProtectionPricing refundProtectionPricing;
    private final BarcodeService barcodes;
    private final EventRepository events;
    private final OrderRepository orders;
    private final TicketRepository tickets;
    private final Clock clock;

    public CheckoutService(SeatHoldService seatHolds, FeeCalculator feeCalculator,
                           RefundProtectionPricing refundProtectionPricing, BarcodeService barcodes,
                           EventRepository events, OrderRepository orders, TicketRepository tickets, Clock clock) {
        this.seatHolds = seatHolds;
        this.feeCalculator = feeCalculator;
        this.refundProtectionPricing = refundProtectionPricing;
        this.barcodes = barcodes;
        this.events = events;
        this.orders = orders;
        this.tickets = tickets;
        this.clock = clock;
    }

    public Order placeOrder(CheckoutRequest request) {
        SeatHold hold = seatHolds.get(request.checkoutId());
        Event event = events.get(hold.eventId());

        if (event.getAgePolicy() == AgePolicy.SIXTEEN_PLUS_ACCOMPANIED
                && request.seats().stream().noneMatch(CheckoutRequest.SeatLine::adult)) {
            throw new BusinessRuleException("A visitor under 16 needs an adult ticket in the same order");
        }

        Order order = new Order(UUID.randomUUID().toString(), request.accountId(), event.getId(), clock.instant());
        for (CheckoutRequest.SeatLine line : request.seats()) {
            BigDecimal fee = feeCalculator.serviceFee(line.faceValue());
            Ticket ticket = new Ticket(UUID.randomUUID().toString(), event.getId(), line.seat(),
                    line.faceValue(), fee, request.accountId(), barcodes.issue());
            ticket.setAdult(line.adult());
            order.getTickets().add(ticket);
            tickets.save(ticket);
        }
        if (request.refundProtection()) {
            order.addRefundProtection(refundProtectionPricing.price(order.ticketTotal()));
        }
        order.setPaymentMethodId(request.paymentMethodId());
        order.setStatus(Order.Status.PAID);
        seatHolds.release(hold.checkoutId());
        return orders.save(order);
    }

    /**
     * Customers sometimes ask to add refund protection after they paid. That is not offered.
     */
    public void addRefundProtectionLater(String orderId) {
        Order order = orders.get(orderId);
        if (order.getStatus() != Order.Status.PENDING_PAYMENT) {
            throw new BusinessRuleException("Refund protection can only be bought together with the tickets");
        }
        order.addRefundProtection(refundProtectionPricing.price(order.ticketTotal()));
    }
}
