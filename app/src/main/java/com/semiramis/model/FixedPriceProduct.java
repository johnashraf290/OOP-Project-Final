package com.semiramis.model;
import java.math.BigDecimal;
public class FixedPriceProduct extends Product {
    public FixedPriceProduct(int id, String sku, String name, String category, BigDecimal basePrice,
                             BigDecimal priceAdj, String size, String color) {
        super(id, sku, name, category, basePrice, priceAdj, size, color);
    }
    @Override public boolean soldByWeight() { return false; }
    @Override public LinePricing quote(BigDecimal weightG, Metal metal) {
        return new LinePricing(BigDecimal.ZERO, BigDecimal.ZERO, getBasePrice().add(getPriceAdjustment()));
    }
}