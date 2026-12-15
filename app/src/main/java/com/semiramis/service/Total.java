package com.semiramis.service;

import java.math.BigDecimal;

/**
 * Generic class: a key of any type K (a day, a category name ...) with an amount of money.
 * Total<String> holds a name, Total<LocalDate> holds a day: one class, many key types.
 */
public class Total<K> {
    private final K key;
    private BigDecimal amount;

    public Total(K key, BigDecimal amount) {
        this.key = key;
        this.amount = amount;
    }

    public void add(BigDecimal more) { amount = amount.add(more); }

    public K getKey() { return key; }
    public BigDecimal getAmount() { return amount; }

    @Override public String toString() { return key + " = " + amount; }
}
