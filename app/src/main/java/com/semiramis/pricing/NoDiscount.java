package com.semiramis.pricing;

import com.semiramis.model.Money;
import com.semiramis.model.Sale;

/** Used when no other rule applies. */
public class NoDiscount implements DiscountPolicy {
    @Override public String name() { return "No discount"; }
    @Override public Money discountFor(Sale sale) { return Money.zeroEgp(); }

    @Override public boolean appliesTo(Sale sale) { return false; }   // overrides the default method
}
