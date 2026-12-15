package com.semiramis.model;

import com.semiramis.exception.UnknownCurrencyException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

/** Latest "rate to EGP" for every currency. EGP is always 1. Two parallel lists: codes.get(i) costs rates.get(i). */
public class ExchangeRateTable {
    private final ArrayList<String> codes = new ArrayList<>();
    private final ArrayList<BigDecimal> rates = new ArrayList<>();

    public ExchangeRateTable() {
        put(Money.EGP, BigDecimal.ONE);
    }

    /** Add or replace the rate of one currency. */
    public void put(String currency, BigDecimal rateToEgp) {
        String code = currency.toUpperCase();
        int i = codes.indexOf(code);
        if (i == -1) {
            codes.add(code);
            rates.add(rateToEgp);
        } else if (!code.equals(Money.EGP)) {
            rates.set(i, rateToEgp);
        }
    }

    public BigDecimal rate(String currency) {
        int i = codes.indexOf(currency.toUpperCase());
        if (i == -1) throw new UnknownCurrencyException("No exchange rate for " + currency);
        return rates.get(i);
    }

    public Money toEgp(Money m) { return Money.egp(m.getAmount().multiply(rate(m.getCurrency()))); }

    /** How much of a foreign currency equals the given EGP amount. */
    public Money fromEgp(Money egp, String currency) {
        return Money.of(egp.getAmount().divide(rate(currency), 2, RoundingMode.HALF_UP), currency);
    }

    public ArrayList<String> getCodes() { return new ArrayList<>(codes); }
}
