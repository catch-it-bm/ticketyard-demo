package com.ticketyard.boxoffice;

import com.ticketyard.common.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    public Order save(Order order) {
        orders.put(order.getId(), order);
        return order;
    }

    public Order get(String id) {
        Order order = orders.get(id);
        if (order == null) {
            throw new NotFoundException("Order", id);
        }
        return order;
    }

    public List<Order> findPaidByEvent(String eventId) {
        return orders.values().stream()
                .filter(o -> o.getEventId().equals(eventId))
                .filter(o -> o.getStatus() == Order.Status.PAID)
                .toList();
    }
}
