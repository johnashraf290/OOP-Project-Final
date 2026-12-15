package com.semiramis.pricing;

import com.semiramis.model.Money;
import com.semiramis.model.Sale;
import java.math.BigDecimal;

/** Discounts never stack: the customer gets the single best one from an array of rules. */
public class BestOfDiscount implements DiscountPolicy {
    private final DiscountPolicy[] policies;          // array of objects (each one a different class)

    public BestOfDiscount(DiscountPolicy[] policies) {
        this.policies = new DiscountPolicy[policies.length];
        for (int i = 0; i < policies.length; i++) {
            this.policies[i] = policies[i];
        }
    }

    /** The bazaar's standard rule set. */
    public static BestOfDiscount standard() {
        DiscountPolicy[] rules = {
                new NoDiscount(),
                new VipDiscount(new BigDecimal("10")),
                new GroupVisitDiscount(20, new BigDecimal("5"))
        };
        return new BestOfDiscount(rules);
    }

    @Override public String name() { return "Best of " + policies.length + " rules"; }

    @Override public Money discountFor(Sale sale) {
        Money best = Money.zeroEgp();
        for (DiscountPolicy p : policies) {
            Money d = p.discountFor(sale);            // polymorphism: each class answers in its own way
            if (d.compareTo(best) > 0) best = d;
        }
        return best;
    }

    /** The rule that gives the biggest discount (or null when none applies). */
    public DiscountPolicy bestRuleFor(Sale sale) {
        DiscountPolicy winner = null;
        Money best = Money.zeroEgp();
        for (DiscountPolicy p : policies) {
            Money d = p.discountFor(sale);
            if (d.compareTo(best) > 0) {
                best = d;
                winner = p;
            }
        }
        return winner;
    }
}
