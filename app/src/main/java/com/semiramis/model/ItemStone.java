package com.semiramis.model;

import com.semiramis.exception.ValidationException;
import java.math.BigDecimal;

/** A stone mounted on a jewelry item. It cannot exist without its item (composition). */
public class ItemStone {
    public static final BigDecimal GRAMS_PER_CARAT = new BigDecimal("0.2");

    private final int id;
    private final String name;
    private final BigDecimal caratWeight;
    private final String clarity;
    private final String color;

    public ItemStone(int id, String name, BigDecimal caratWeight, String clarity, String color) {
        if (caratWeight == null)
            throw new ValidationException("Stone carat weight is required");
        if (caratWeight.signum() <= 0)
            throw new ValidationException("Stone carat weight must be positive");
        this.id = id;
        this.name = name;
        this.caratWeight = caratWeight;
        this.clarity = clarity;
        this.color = color;
    }

    public BigDecimal grams() { return caratWeight.multiply(GRAMS_PER_CARAT); }

    public int getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getCaratWeight() { return caratWeight; }
    public String getClarity() { return clarity; }
    public String getColor() { return color; }
}
