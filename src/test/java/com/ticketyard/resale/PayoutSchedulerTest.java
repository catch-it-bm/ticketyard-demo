package com.ticketyard.resale;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PayoutSchedulerTest {

    @Test
    void paysFiveWorkingDaysAfterTheEvent() {
        // Saturday event -> paid the following Friday
        assertThat(PayoutScheduler.payoutDate(LocalDate.of(2027, 3, 6))).isEqualTo(LocalDate.of(2027, 3, 12));
    }

    @Test
    void skipsTheWeekend() {
        // Wednesday event -> paid Wednesday a week later
        assertThat(PayoutScheduler.payoutDate(LocalDate.of(2027, 3, 3))).isEqualTo(LocalDate.of(2027, 3, 10));
    }
}
