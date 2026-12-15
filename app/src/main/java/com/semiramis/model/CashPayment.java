package com.semiramis.model;
import com.semiramis.exception.InvalidPaymentException;

public class CashPayment extends PaymentMethod {
    public CashPayment() { super("Cash"); }

    @Override public void validate(Money egpValue) {
        if (!egpValue.isPositive()) throw new InvalidPaymentException("Cash amount must be positive");
    }
}
