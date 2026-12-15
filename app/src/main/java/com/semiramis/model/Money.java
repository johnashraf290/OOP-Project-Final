package com.semiramis.model;

import com.semiramis.exception.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Immutable money value: an amount (2 decimals) in one currency. The class is final and so are its fields. */
public final class Money implements Comparable<Money> {
    public static final String EGP = "EGP";

    private final BigDecimal amount;
    private final String currency;

    // private constructor: objects are made through the static methods below
    private Money(BigDecimal amount, String currency) {
        if (amount == null) throw new ValidationException("Amount is required");
        if (currency == null)
            throw new ValidationException("Currency is required");
        if (currency.length() != 3)
            throw new ValidationException("Currency must be a 3-letter ISO code");
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency.toUpperCase();
    }

    // overloaded static methods: same name, different parameter types
    public static Money of(BigDecimal amount, String currency) { return new Money(amount, currency); }
    public static Money of(String amount, String currency) { return new Money(new BigDecimal(amount), currency); }
    public static Money egp(BigDecimal amount) { return new Money(amount, EGP); }
    public static Money egp(String amount) { return new Money(new BigDecimal(amount), EGP); }
    public static Money zeroEgp() { return new Money(BigDecimal.ZERO, EGP); }

    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }

    public Money plus(Money o) { requireSame(o); return new Money(amount.add(o.amount), currency); }
    public Money minus(Money o) { requireSame(o); return new Money(amount.subtract(o.amount), currency); }
    public Money times(BigDecimal factor) { return new Money(amount.multiply(factor), currency); }
    public Money times(int factor) { return times(BigDecimal.valueOf(factor)); }
    public boolean isPositive() { return amount.signum() > 0; }
    public boolean isZero() { return amount.signum() == 0; }

    private void requireSame(Money o) {
        if (!currency.equals(o.currency))
            throw new ValidationException("Cannot combine " + currency + " with " + o.currency);
    }

    @Override public int compareTo(Money o) { requireSame(o); return amount.compareTo(o.amount); }

    @Override public boolean equals(Object o) {
        if (!(o instanceof Money)) return false;
        Money m = (Money) o;                                   // downcasting
        return m.currency.equals(currency) && m.amount.compareTo(amount) == 0;
    }

    @Override public int hashCode() { return amount.stripTrailingZeros().hashCode() * 31 + currency.hashCode(); }

    @Override public String toString() { return String.format(Locale.US, "%,.2f %s", amount, currency); }
}