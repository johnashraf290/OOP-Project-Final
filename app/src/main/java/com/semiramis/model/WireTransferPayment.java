package com.semiramis.model;
import com.semiramis.exception.InvalidPaymentException;

public class WireTransferPayment extends PaymentMethod {
    public static final Money MINIMUM = Money.egp("5000");

    public WireTransferPayment() { super("Wire Transfer"); }

    @Override public void validate(Money egpValue) {
        if (egpValue.compareTo(MINIMUM) < 0)
            throw new InvalidPaymentException("Wire transfers start at " + MINIMUM);
    }
}
