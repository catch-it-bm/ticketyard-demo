package com.ticketyard.boxoffice.api;

import com.ticketyard.boxoffice.Order;
import com.ticketyard.boxoffice.OrderRepository;
import com.ticketyard.boxoffice.checkout.CheckoutRequest;
import com.ticketyard.boxoffice.checkout.CheckoutService;
import com.ticketyard.boxoffice.checkout.SeatHold;
import com.ticketyard.boxoffice.checkout.SeatHoldService;
import com.ticketyard.boxoffice.refunds.RefundDecision;
import com.ticketyard.boxoffice.refunds.RefundPolicy;
import com.ticketyard.event.EventRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/box-office")
public class OrderController {

    private final SeatHoldService seatHolds;
    private final CheckoutService checkout;
    private final RefundPolicy refundPolicy;
    private final OrderRepository orders;
    private final EventRepository events;

    public OrderController(SeatHoldService seatHolds, CheckoutService checkout, RefundPolicy refundPolicy,
                           OrderRepository orders, EventRepository events) {
        this.seatHolds = seatHolds;
        this.checkout = checkout;
        this.refundPolicy = refundPolicy;
        this.orders = orders;
        this.events = events;
    }

    public record HoldRequest(String eventId, List<String> seats) {
    }

    @PostMapping("/holds")
    public SeatHold hold(@RequestBody HoldRequest request) {
        return seatHolds.hold(request.eventId(), request.seats());
    }

    @PostMapping("/orders")
    public Order placeOrder(@RequestBody CheckoutRequest request) {
        return checkout.placeOrder(request);
    }

    @GetMapping("/orders/{id}/refund")
    public RefundDecision refundCheck(@PathVariable String id) {
        Order order = orders.get(id);
        return refundPolicy.evaluateCustomerRequest(order, events.get(order.getEventId()));
    }
}
