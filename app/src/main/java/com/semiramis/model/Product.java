package com.semiramis.model;
import com.semiramis.exception.ValidationException;
import java.math.BigDecimal;
public abstract class Product {
    public static final String GOLD_JEWELRY = "Gold Jewelry";
    public static final String SILVER = "Silver";
    public static final String ALABASTER = "Alabaster";
    public static final String PAPYRUS = "Papyrus";
    public static final String[] CATEGORIES = { GOLD_JEWELRY, SILVER, ALABASTER, PAPYRUS };

    private final int id;
    private final String sku;
    private final String name;
    private final String category;
    private final BigDecimal basePrice;
    private final BigDecimal priceAdjustment;
    private final String size;
    private final String color;

    protected Product(int id, String sku, String name, String category, BigDecimal basePrice,
                      BigDecimal priceAdjustment, String size, String color) {
        if (sku == null || sku.isBlank()) throw new ValidationException("SKU is required");
        if (name == null || name.isBlank()) throw new ValidationException("Product name is required");
        if (basePrice == null)
            throw new ValidationException("Base price is required");
        if (basePrice.signum() < 0)
            throw new ValidationException("Base price cannot be negative");
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.category = checkCategory(category);
        this.basePrice = basePrice;
        this.priceAdjustment = priceAdjustment == null ? BigDecimal.ZERO : priceAdjustment;
        this.size = size;
        this.color = color;
    }

    public static String checkCategory(String s) {
        if (s == null) throw new ValidationException("Category is required");
        for (String c : CATEGORIES) {
            if (c.equalsIgnoreCase(s.trim())) return c;
        }
        throw new ValidationException("Unknown category: " + s);
    }

    public abstract boolean soldByWeight();

    public abstract LinePricing quote(BigDecimal weightG, Metal metal);

    public int getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public BigDecimal getBasePrice() { return basePrice; }
    public BigDecimal getPriceAdjustment() { return priceAdjustment; }
    public String getSize() { return size; }
    public String getColor() { return color; }

    @Override public String toString() { return sku + " - " + name; }
}
