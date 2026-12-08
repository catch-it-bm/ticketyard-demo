package com.ticketyard.resale;

import com.ticketyard.boxoffice.BarcodeService;
import com.ticketyard.boxoffice.Ticket;
import com.ticketyard.boxoffice.TicketRepository;
import com.ticketyard.common.BusinessRuleException;
import com.ticketyard.common.NotFoundException;
import com.ticketyard.event.Event;
import com.ticketyard.event.EventRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class ResaleListingService {

    static final BigDecimal MAX_MARKUP = new BigDecimal("1.20");

    private final TicketRepository tickets;
    private final EventRepository events;
    private final ResaleCutoff cutoff;
    private final BarcodeService barcodes;
    private final PayoutScheduler payouts;
    private final Clock clock;
    private final Map<String, ResaleListing> listings = new ConcurrentHashMap<>();

    public ResaleListingService(TicketRepository tickets, EventRepository events, ResaleCutoff cutoff,
                                BarcodeService barcodes, PayoutScheduler payouts, Clock clock) {
        this.tickets = tickets;
        this.events = events;
        this.cutoff = cutoff;
        this.barcodes = barcodes;
        this.payouts = payouts;
        this.clock = clock;
    }

    public ResaleListing list(String ticketId, String sellerAccountId, BigDecimal askingPrice) {
        Ticket ticket = tickets.get(ticketId);
        if (!ticket.getOwnerAccountId().equals(sellerAccountId)) {
            throw new BusinessRuleException("Only the ticket owner can list it for resale");
        }
        cutoff.assertOpen(events.get(ticket.getEventId()));

        BigDecimal maxPrice = maxPrice(ticket);
        if (askingPrice.compareTo(maxPrice) > 0) {
            throw new BusinessRuleException("Asking price is above the maximum of " + maxPrice);
        }
        ResaleListing listing = new ResaleListing(UUID.randomUUID().toString(), ticketId, sellerAccountId,
                askingPrice, clock.instant());
        listings.put(listing.getId(), listing);
        return listing;
    }

    /** The most a seller may ask: the marked-up face value plus the service fee the buyer paid. */
    public BigDecimal maxPrice(Ticket ticket) {
        BigDecimal markedUp = ticket.getFaceValue().multiply(MAX_MARKUP);
        return markedUp.add(ticket.getServiceFee()).setScale(2, RoundingMode.HALF_UP);
    }

    public ResaleListing buy(String listingId, String buyerAccountId) {
        ResaleListing listing = listings.get(listingId);
        if (listing == null || listing.getStatus() != ResaleListing.Status.ACTIVE) {
            throw new NotFoundException("Active listing", listingId);
        }
        Ticket ticket = tickets.get(listing.getTicketId());
        Event event = events.get(ticket.getEventId());
        cutoff.assertOpen(event);

        String oldBarcode = ticket.getBarcode();
        ticket.setOwnerAccountId(buyerAccountId);
        ticket.setBarcode(barcodes.issue());
        barcodes.revoke(oldBarcode);

        listing.setBuyerAccountId(buyerAccountId);
        listing.setStatus(ResaleListing.Status.SOLD);
        payouts.schedule(listing, event);
        return listing;
    }
}
