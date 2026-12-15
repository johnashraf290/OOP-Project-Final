package com.semiramis.model;

import com.semiramis.exception.ValidationException;

/** End-of-shift count of one currency in the drawer. */
public class CashDrawerCount {
    private final int sessionId;
    private final Money counted;
    private final Money expected;

    public CashDrawerCount(int sessionId, Money counted, Money expected) {
        if (!counted.getCurrency().equals(expected.getCurrency()))
            throw new ValidationException("Counted and expected amounts must use the same currency");
        this.sessionId = sessionId;
        this.counted = counted;
        this.expected = expected;
    }

    /** Derived: counted minus expected (negative = shortage). */
    public Money variance() { return counted.minus(expected); }
    public boolean isBalanced() { return variance().isZero(); }

    public int getSessionId() { return sessionId; }
    public Money getCounted() { return counted; }
    public Money getExpected() { return expected; }
}
