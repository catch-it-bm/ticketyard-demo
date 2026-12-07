package com.ticketyard.boxoffice;

import com.ticketyard.common.NotFoundException;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class TicketRepository {

    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();
    private final Map<String, String> ticketIdByBarcode = new ConcurrentHashMap<>();

    public Ticket save(Ticket ticket) {
        tickets.put(ticket.getId(), ticket);
        ticketIdByBarcode.put(ticket.getBarcode(), ticket.getId());
        return ticket;
    }

    public Ticket get(String id) {
        Ticket ticket = tickets.get(id);
        if (ticket == null) {
            throw new NotFoundException("Ticket", id);
        }
        return ticket;
    }

    public Optional<Ticket> findByBarcode(String barcode) {
        return Optional.ofNullable(ticketIdByBarcode.get(barcode)).map(tickets::get);
    }
}
