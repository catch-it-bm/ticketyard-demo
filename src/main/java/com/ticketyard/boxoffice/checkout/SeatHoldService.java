package com.ticketyard.boxoffice.checkout;

import com.ticketyard.common.BusinessRuleException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Holds seats while a buyer is in checkout, and releases them when the checkout is not paid in time.
 */
@Service
public class SeatHoldService {

    static final Duration HOLD_DURATION = Duration.ofMinutes(10);

    private final Clock clock;
    private final Map<String, SeatHold> holds = new ConcurrentHashMap<>();

    public SeatHoldService(Clock clock) {
        this.clock = clock;
    }

    public SeatHold hold(String eventId, List<String> seats) {
        for (String seat : seats) {
            if (isHeld(eventId, seat)) {
                throw new BusinessRuleException("Seat " + seat + " is already held");
            }
        }
        Instant now = clock.instant();
        SeatHold hold = new SeatHold(UUID.randomUUID().toString(), eventId, List.copyOf(seats), now.plus(HOLD_DURATION));
        holds.put(hold.checkoutId(), hold);
        return hold;
    }

    public SeatHold get(String checkoutId) {
        SeatHold hold = holds.get(checkoutId);
        if (hold == null || hold.isExpired(clock.instant())) {
            throw new BusinessRuleException("Checkout has expired, seats were released");
        }
        return hold;
    }

    public void release(String checkoutId) {
        holds.remove(checkoutId);
    }

    @Scheduled(fixedDelay = 30_000)
    public void releaseExpired() {
        Instant now = clock.instant();
        holds.values().removeIf(hold -> hold.isExpired(now));
    }

    private boolean isHeld(String eventId, String seat) {
        Instant now = clock.instant();
        return holds.values().stream()
                .filter(h -> !h.isExpired(now))
                .anyMatch(h -> h.eventId().equals(eventId) && h.seats().contains(seat));
    }
}
