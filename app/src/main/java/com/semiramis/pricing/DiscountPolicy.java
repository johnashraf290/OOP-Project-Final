package com.semiramis.pricing;

import com.semiramis.model.Money;
import com.semiramis.model.Sale;

/** Strategy pattern: each rule decides how much discount a sale earns. */
public interface DiscountPolicy {
    String name();

    Money discountFor(Sale sale);

    /** Default method: every rule gets it for free, and may override it. */
    default boolean appliesTo(Sale sale) {
        return discountFor(sale).isPositive();
    }
}
