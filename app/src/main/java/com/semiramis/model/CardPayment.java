package com.semiramis.model;
import com.semiramis.exception.InvalidPaymentException;
public class CardPayment extends PaymentMethod {
    public static final Money LIMIT = Money.egp("500000");

    public CardPayment(String network) { super(network); }

    @Override public void validate(Money egpValue) {
        if (!egpValue.isPositive()) throw new InvalidPaymentException("Card amount must be positive");
        if (egpValue.compareTo(LIMIT) > 0)
            throw new InvalidPaymentException(getLabel() + " payments are limited to " + LIMIT + " per transaction");
    }
}
