package com.ticketyard.boxoffice.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class RefundProtectionPricing {

    private static final BigDecimal RATE = new BigDecimal("0.07");

    public BigDecimal price(BigDecimal ticketTotal) {
        return ticketTotal.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
