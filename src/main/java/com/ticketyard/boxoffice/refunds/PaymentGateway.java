package com.ticketyard.boxoffice.refunds;

import java.math.BigDecimal;

public interface PaymentGateway {

    void refund(String paymentMethodId, BigDecimal amount, String reference);
}
