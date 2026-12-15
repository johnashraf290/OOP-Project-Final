package com.semiramis.model;
import com.semiramis.exception.InvalidPaymentException;
public abstract class PaymentMethod {

    public static final String[] LABELS = { "Cash", "Visa", "Mastercard", "Wire Transfer" };
    private final String label;

    protected PaymentMethod(String label) { this.label = label; }

    public String getLabel() { return label; }

    public abstract void validate(Money egpValue);

    public static PaymentMethod fromLabel(String s) {
        if (s == null) throw new InvalidPaymentException("Payment method is required");
        switch (s) {
            case "Cash":
                return new CashPayment();
            case "Visa":
            case "Mastercard":
                return new CardPayment(s);
            case "Wire Transfer":
                return new WireTransferPayment();
            default:
                throw new InvalidPaymentException("Unknown payment method: " + s);
        }
    }

    @Override public String toString() { return label; }
}