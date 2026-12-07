package com.ticketyard.boxoffice.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FeeCalculatorTest {

    private final FeeCalculator calculator = new FeeCalculator();

    @Test
    void tenPercentOfFaceValue() {
        assertThat(calculator.serviceFee(new BigDecimal("42.00"))).isEqualByComparingTo("4.20");
    }

    @Test
    void neverBelowMinimum() {
        assertThat(calculator.serviceFee(new BigDecimal("8.00"))).isEqualByComparingTo("1.50");
    }

    @Test
    void neverAboveMaximum() {
        assertThat(calculator.serviceFee(new BigDecimal("120.00"))).isEqualByComparingTo("6.00");
    }
}
