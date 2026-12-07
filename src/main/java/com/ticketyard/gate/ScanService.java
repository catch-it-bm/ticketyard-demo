package com.ticketyard.gate;

import com.ticketyard.boxoffice.BarcodeService;
import com.ticketyard.boxoffice.Ticket;
import com.ticketyard.boxoffice.TicketRepository;
import com.ticketyard.event.AgePolicy;
import com.ticketyard.event.Event;
import com.ticketyard.event.EventRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Validates a barcode scanned at a Gate entrance.
 */
@Service
public class ScanService {

    static final int MAX_FESTIVAL_REENTRIES_PER_DAY = 3;

    private final TicketRepository tickets;
    private final EventRepository events;
    private final BarcodeService barcodes;
    private final ScanLog scanLog;
    private final Clock clock;

    public ScanService(TicketRepository tickets, EventRepository events, BarcodeService barcodes,
                       ScanLog scanLog, Clock clock) {
        this.tickets = tickets;
        this.events = events;
        this.barcodes = barcodes;
        this.scanLog = scanLog;
        this.clock = clock;
    }

    public ScanResult scanIn(String barcode, String eventId, String gateId, boolean idChecked) {
        if (barcodes.isRevoked(barcode)) {
            return ScanResult.of(ScanOutcome.INVALID, "Invalid");
        }
        Optional<Ticket> found = tickets.findByBarcode(barcode);
        if (found.isEmpty() || !found.get().getEventId().equals(eventId)) {
            return ScanResult.of(ScanOutcome.INVALID, "Invalid");
        }
        Event event = events.get(eventId);

        if (event.getAgePolicy() == AgePolicy.EIGHTEEN_PLUS && !idChecked) {
            return ScanResult.of(ScanOutcome.CHECK_ID, "Check ID (18+)");
        }

        Instant now = clock.instant();
        Optional<ScanRecord> firstIn = scanLog.firstIn(barcode);
        if (firstIn.isPresent()) {
            ScanResult reentry = checkReentry(event, barcode, firstIn.get(), now);
            if (reentry != null) {
                return reentry;
            }
        }

        scanLog.add(new ScanRecord(barcode, eventId, gateId, ScanRecord.Direction.IN, now));
        return ScanResult.of(ScanOutcome.ACCEPTED, "Welcome");
    }

    public ScanResult scanOut(String barcode, String eventId, String gateId) {
        Event event = events.get(eventId);
        if (!event.isFestival()) {
            return ScanResult.of(ScanOutcome.INVALID, "No re-entry at this event");
        }
        scanLog.add(new ScanRecord(barcode, eventId, gateId, ScanRecord.Direction.OUT, clock.instant()));
        return ScanResult.of(ScanOutcome.ACCEPTED, "Scanned out");
    }

    private ScanResult checkReentry(Event event, String barcode, ScanRecord firstIn, Instant now) {
        ScanResult alreadyUsed = new ScanResult(ScanOutcome.ALREADY_USED, "Already used",
                firstIn.at(), firstIn.gateId());
        if (!event.isFestival()) {
            return alreadyUsed;
        }
        boolean scannedOut = scanLog.last(barcode)
                .map(r -> r.direction() == ScanRecord.Direction.OUT)
                .orElse(false);
        if (!scannedOut) {
            return alreadyUsed;
        }
        long reentries = scanLog.entriesOn(barcode, now) - 1;
        if (reentries >= MAX_FESTIVAL_REENTRIES_PER_DAY) {
            return ScanResult.of(ScanOutcome.REENTRY_LIMIT, "Re-entry limit reached for today");
        }
        return null;
    }
}
