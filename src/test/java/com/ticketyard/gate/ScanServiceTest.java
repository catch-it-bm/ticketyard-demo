package com.ticketyard.gate;

import static org.assertj.core.api.Assertions.assertThat;

import com.ticketyard.boxoffice.BarcodeService;
import com.ticketyard.boxoffice.Ticket;
import com.ticketyard.boxoffice.TicketRepository;
import com.ticketyard.event.AgePolicy;
import com.ticketyard.event.Event;
import com.ticketyard.event.EventRepository;
import com.ticketyard.event.EventType;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScanServiceTest {

    private final Instant now = Instant.parse("2027-06-12T18:00:00Z");
    private final TicketRepository tickets = new TicketRepository();
    private final EventRepository events = new EventRepository();
    private ScanService scans;

    @BeforeEach
    void setUp() {
        events.save(new Event("concert-1", "Harbour Nights", "venue-1", EventType.CONCERT, AgePolicy.ALL_AGES, now));
        tickets.save(new Ticket("t1", "concert-1", "A-1", new BigDecimal("40"), new BigDecimal("4"), "acc-1", "BC1"));
        scans = new ScanService(tickets, events, new BarcodeService(), new ScanLog(), Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void acceptsFirstScan() {
        assertThat(scans.scanIn("BC1", "concert-1", "gate-north", false).outcome()).isEqualTo(ScanOutcome.ACCEPTED);
    }

    @Test
    void secondScanShowsAlreadyUsedWithFirstGate() {
        scans.scanIn("BC1", "concert-1", "gate-north", false);
        ScanResult second = scans.scanIn("BC1", "concert-1", "gate-south", false);
        assertThat(second.outcome()).isEqualTo(ScanOutcome.ALREADY_USED);
        assertThat(second.firstScanGate()).isEqualTo("gate-north");
        assertThat(second.firstScanAt()).isEqualTo(now);
    }
}
