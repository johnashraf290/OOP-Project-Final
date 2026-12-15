package com.semiramis.model;
import com.semiramis.exception.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
/** Gold / silver product: price = weight x gram rate + making charge. */
public class JewelryProduct extends Product {
    public static final BigDecimal GOLD_MAKING_RATE = new BigDecimal("0.12");
    public static final BigDecimal SILVER_MAKING_RATE = new BigDecimal("0.25");

    private final BigDecimal makingRate;

    public JewelryProduct(int id, String sku, String name, String category, BigDecimal basePrice,
                          BigDecimal priceAdj, String size, String color, BigDecimal makingRate) {
        super(id, sku, name, category, basePrice, priceAdj, size, color);
        this.makingRate = makingRate;
    }

    @Override public boolean soldByWeight() { return true; }

    @Override public LinePricing quote(BigDecimal weightG, Metal metal) {
        if (metal == null) throw new ValidationException("A metal is required to price " + getName());
        if (weightG == null)
            throw new ValidationException("Weight is required");
        if (weightG.signum() <= 0)
            throw new ValidationException("Weight must be positive");
        BigDecimal rate = metal.getSellPerGram();                      // frozen on the line afterwards
        BigDecimal metalValue = weightG.multiply(rate);
        BigDecimal making = metalValue.multiply(makingRate).add(getPriceAdjustment()).add(getBasePrice())
                .setScale(2, RoundingMode.HALF_UP);
        return new LinePricing(weightG, rate, making);
    }

    public BigDecimal getMakingRate() { return makingRate; }
}
