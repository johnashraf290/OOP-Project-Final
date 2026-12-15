package com.semiramis.model;

import com.semiramis.exception.ValidationException;
import java.math.BigDecimal;

/** One line of an invoice. It cannot exist without its Sale (composition). */
public class SaleLine {
    private final Product product;
    private final String tagNo;
    private final int qty;
    private final BigDecimal weightG;
    private final BigDecimal appliedRate;     // frozen at sale time so later rate changes do not rewrite history
    private final BigDecimal makingCharge;
    private final Metal metal;                // only for weight-priced lines; lets the line be re-quoted

    /** Fixed-price line (no metal). Chains to the full constructor with this(...). */
    public SaleLine(Product product, String tagNo, int qty, LinePricing pricing) {
        this(product, tagNo, qty, pricing, null);
    }

    public SaleLine(Product product, String tagNo, int qty, LinePricing pricing, Metal metal) {
        if (qty <= 0) throw new ValidationException("Quantity must be positive");
        this.product = product;
        this.tagNo = tagNo;
        this.qty = qty;
        this.weightG = pricing.getWeightG();
        this.appliedRate = pricing.getAppliedRate();
        this.makingCharge = pricing.getMakingCharge();
        this.metal = metal;
    }

    public boolean isWeightPriced() { return metal != null; }

    /** The same line quoted again at a new gram rate (lines never change, so this is a new object). */
    public SaleLine repricedAt(BigDecimal sellRate) {
        if (!isWeightPriced()) return this;
        if (sellRate.compareTo(appliedRate) == 0) return this;
        return new SaleLine(product, tagNo, qty, product.quote(weightG, new Metal(metal, sellRate)), metal);
    }

    /** Derived: (weight x rate + making charge) x quantity. */
    public Money lineTotal() {
        return Money.egp(weightG.multiply(appliedRate).add(makingCharge).multiply(BigDecimal.valueOf(qty)));
    }

    public Product getProduct() { return product; }
    public String getTagNo() { return tagNo; }
    public int getQty() { return qty; }
    public BigDecimal getWeightG() { return weightG; }
    public BigDecimal getAppliedRate() { return appliedRate; }
    public BigDecimal getMakingCharge() { return makingCharge; }
    public Metal getMetal() { return metal; }
}
