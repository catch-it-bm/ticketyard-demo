package com.ticketyard.resale;

import com.ticketyard.event.Event;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Plans when the seller of a resold ticket gets paid.
 */
@Component
public class PayoutScheduler {

    static final int PAYOUT_DELAY_WORKING_DAYS = 5;
    private static final ZoneId ZONE = ZoneId.of("Europe/Brussels");

    public record Payout(String listingId, String sellerAccountId, LocalDate payOn) {
    }

    private final List<Payout> planned = new ArrayList<>();

    public Payout schedule(ResaleListing listing, Event event) {
        LocalDate eventDay = event.getDoorsOpen().atZone(ZONE).toLocalDate();
        Payout payout = new Payout(listing.getId(), listing.getSellerAccountId(), payoutDate(eventDay));
        planned.add(payout);
        return payout;
    }

    static LocalDate payoutDate(LocalDate eventDay) {
        LocalDate day = eventDay;
        int added = 0;
        while (added < PAYOUT_DELAY_WORKING_DAYS) {
            day = day.plusDays(1);
            if (day.getDayOfWeek() != DayOfWeek.SATURDAY && day.getDayOfWeek() != DayOfWeek.SUNDAY) {
                added++;
            }
        }
        return day;
    }

    public List<Payout> planned() {
        return List.copyOf(planned);
    }
}
