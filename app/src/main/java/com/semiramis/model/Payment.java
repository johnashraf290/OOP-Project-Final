package com.semiramis.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A payment in any accepted currency, with the exchange rate frozen at settlement time. */
public class Payment {
    private final PaymentMethod method;
    private final Money amount;
    private final BigDecimal exchangeRate;
    private final LocalDateTime date;

    /** Used when a payment is loaded back from the database. */
    public Payment(PaymentMethod method, Money amount, BigDecimal rate, LocalDateTime date) {
        this.method = method;
        this.amount = amount;
        this.exchangeRate = rate;
        this.date = date;
    }

    /** A new payment: validates the amount with the chosen channel's rules, then freezes today's rate. */
    public Payment(PaymentMethod method, Money amount, ExchangeRateTable rates) {
        this(method, amount, rates.rate(amount.getCurrency()), LocalDateTime.now());
        method.validate(rates.toEgp(amount));
    }

    public Money amountInEgp() { return Money.egp(amount.getAmount().multiply(exchangeRate)); }

    public PaymentMethod getMethod() { return method; }
    public Money getAmount() { return amount; }
    public BigDecimal getExchangeRate() { return exchangeRate; }
    public LocalDateTime getDate() { return date; }
}
