package com.ticketyard.boxoffice.refunds;

import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Stand-in for the payment provider in local runs.
 */
@Component
public class LoggingPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(LoggingPaymentGateway.class);

    @Override
    public void refund(String paymentMethodId, BigDecimal amount, String reference) {
        log.info("Refund {} to {} ({})", amount, paymentMethodId, reference);
    }
}
