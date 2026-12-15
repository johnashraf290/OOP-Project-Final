package com.semiramis.pricing;

import com.semiramis.model.Money;
import com.semiramis.model.Sale;
import java.math.BigDecimal;

/** VIP customers get a percentage off the subtotal. */
public class VipDiscount implements DiscountPolicy {
    private final BigDecimal percent;
    public VipDiscount(BigDecimal percent) { this.percent = percent; }
    @Override public String name() { return "VIP " + percent + "%"; }
    @Override public Money discountFor(Sale sale) {
        if (sale.getCustomer() == null || !sale.getCustomer().isVip()) return Money.zeroEgp();
        return sale.subtotal().times(percent.movePointLeft(2));
    }
}
