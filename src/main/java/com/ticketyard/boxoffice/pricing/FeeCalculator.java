package com.ticketyard.boxoffice.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/**
 * Calculates the Ticketyard service fee for a single ticket.
 */
@Component
public class FeeCalculator {

    static final BigDecimal FEE_RATE = new BigDecimal("0.10");
    static final BigDecimal MIN_FEE = new BigDecimal("1.50");
    static final BigDecimal MAX_FEE = new BigDecimal("6.00");

    public BigDecimal serviceFee(BigDecimal faceValue) {
        if (faceValue.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal fee = faceValue.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        if (fee.compareTo(MIN_FEE) < 0) {
            return MIN_FEE;
        }
        if (fee.compareTo(MAX_FEE) > 0) {
            return MAX_FEE;
        }
        return fee;
    }
}
