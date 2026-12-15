package com.semiramis.pricing;

import com.semiramis.model.Money;
import com.semiramis.model.Sale;
import java.math.BigDecimal;

/** Large tour groups (party size at or above the threshold) get a group discount. */
public class GroupVisitDiscount implements DiscountPolicy {
    private final int minPartySize;
    private final BigDecimal percent;
    public GroupVisitDiscount(int minPartySize, BigDecimal percent) {
        this.minPartySize = minPartySize;
        this.percent = percent;
    }
    @Override public String name() { return "Group " + percent + "%"; }
    @Override public Money discountFor(Sale sale) {
        if (sale.getVisit() == null || sale.getVisit().getPartySize() < minPartySize) return Money.zeroEgp();
        return sale.subtotal().times(percent.movePointLeft(2));
    }
}
