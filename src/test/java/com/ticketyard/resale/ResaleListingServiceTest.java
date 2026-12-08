package com.ticketyard.resale;

import static org.assertj.core.api.Assertions.assertThat;

import com.ticketyard.boxoffice.Ticket;
import java.math.BigDecimal;
import java.time.Clock;
import org.junit.jupiter.api.Test;

class ResaleListingServiceTest {

    private final ResaleListingService service =
            new ResaleListingService(null, null, null, null, null, Clock.systemUTC());

    @Test
    void maxPriceForFiftyEuroTicket() {
        Ticket ticket = new Ticket("t1", "e1", "A-12", new BigDecimal("50.00"), new BigDecimal("5.00"), "acc", "TY1");
        assertThat(service.maxPrice(ticket)).isEqualByComparingTo("65.00");
    }
}
