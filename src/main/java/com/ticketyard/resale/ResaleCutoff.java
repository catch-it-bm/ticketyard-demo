package com.ticketyard.resale;

import com.ticketyard.common.BusinessRuleException;
import com.ticketyard.event.Event;
import java.time.Clock;
import java.time.Duration;
import org.springframework.stereotype.Component;

/**
 * Shared check for transfers and resale: both close shortly before doors open.
 */
@Component
public class ResaleCutoff {

    static final Duration CUTOFF_BEFORE_DOORS = Duration.ofHours(2);

    private final Clock clock;

    public ResaleCutoff(Clock clock) {
        this.clock = clock;
    }

    public void assertOpen(Event event) {
        if (!clock.instant().isBefore(event.getDoorsOpen().minus(CUTOFF_BEFORE_DOORS))) {
            throw new BusinessRuleException("Transfers and resale are closed for this event");
        }
    }
}
