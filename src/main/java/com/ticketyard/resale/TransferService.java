package com.ticketyard.resale;

import com.ticketyard.boxoffice.BarcodeService;
import com.ticketyard.boxoffice.Ticket;
import com.ticketyard.boxoffice.TicketRepository;
import com.ticketyard.common.BusinessRuleException;
import com.ticketyard.event.Event;
import com.ticketyard.event.EventRepository;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;

/**
 * Sends a ticket from one account to another, for free (for example to a friend).
 */
@Service
public class TransferService {

    static final int MAX_TRANSFERS_PER_EVENT = 4;

    private final TicketRepository tickets;
    private final EventRepository events;
    private final ResaleCutoff cutoff;
    private final BarcodeService barcodes;
    private final Map<String, AtomicInteger> transfersByAccountAndEvent = new ConcurrentHashMap<>();

    public TransferService(TicketRepository tickets, EventRepository events, ResaleCutoff cutoff,
                           BarcodeService barcodes) {
        this.tickets = tickets;
        this.events = events;
        this.cutoff = cutoff;
        this.barcodes = barcodes;
    }

    public Ticket transfer(String ticketId, String fromAccountId, String toAccountId) {
        Ticket ticket = tickets.get(ticketId);
        if (!ticket.getOwnerAccountId().equals(fromAccountId)) {
            throw new BusinessRuleException("Only the ticket owner can transfer it");
        }
        if (fromAccountId.equals(toAccountId)) {
            throw new BusinessRuleException("Cannot transfer a ticket to yourself");
        }
        Event event = events.get(ticket.getEventId());
        cutoff.assertOpen(event);

        AtomicInteger count = transfersByAccountAndEvent
                .computeIfAbsent(fromAccountId + "|" + event.getId(), k -> new AtomicInteger());
        if (count.get() > MAX_TRANSFERS_PER_EVENT) {
            throw new BusinessRuleException("Transfer limit reached for this event");
        }

        ticket.setOwnerAccountId(toAccountId);
        ticket.setBarcode(barcodes.issue());
        count.incrementAndGet();
        return tickets.save(ticket);
    }
}
