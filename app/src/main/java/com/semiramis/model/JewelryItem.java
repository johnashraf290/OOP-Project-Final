package com.semiramis.model;

import com.semiramis.exception.ItemNotAvailableException;
import com.semiramis.exception.ValidationException;
import java.math.BigDecimal;
import java.util.ArrayList;

/** One physical, tagged piece of jewelry (an instance of a catalog Product). */
public class JewelryItem {
    public static final String IN_SHOWCASE = "In Showcase";
    public static final String WORKSHOP = "Workshop";
    public static final String SOLD = "Sold";
    public static final String RESERVED = "Reserved";
    public static final String[] STATUSES = { IN_SHOWCASE, WORKSHOP, SOLD, RESERVED };

    private final int id;
    private final String tagNo;
    private final String hallmarkNo;
    private final BigDecimal grossWeight;
    private String status;
    private final Product product;
    private final Metal metal;
    private final ArrayList<ItemStone> stones = new ArrayList<>();

    public JewelryItem(int id, String tagNo, String hallmarkNo, BigDecimal grossWeight,
                       String status, Product product, Metal metal) {
        if (grossWeight == null)
            throw new ValidationException("Gross weight is required");
        if (grossWeight.signum() <= 0)
            throw new ValidationException("Gross weight must be positive");
        this.id = id;
        this.tagNo = tagNo;
        this.hallmarkNo = hallmarkNo;
        this.grossWeight = grossWeight;
        this.status = checkStatus(status);
        this.product = product;
        this.metal = metal;
    }

    public static String checkStatus(String s) {
        if (s == null) throw new ValidationException("Status is required");
        for (String x : STATUSES) {
            if (x.equalsIgnoreCase(s.trim())) return x;
        }
        throw new ValidationException("Unknown status: " + s);
    }

    public void addStone(ItemStone s) { stones.add(s); }

    /** Derived: gross weight minus the weight of mounted stones. */
    public BigDecimal netMetalWeight() {
        BigDecimal stoneGrams = BigDecimal.ZERO;
        for (ItemStone s : stones) {
            stoneGrams = stoneGrams.add(s.grams());
        }
        return grossWeight.subtract(stoneGrams);
    }

    public void markSold() {
        if (!status.equals(IN_SHOWCASE))
            throw new ItemNotAvailableException("Item " + tagNo + " is not in the showcase (" + status + ")");
        status = SOLD;
    }

    public int getId() { return id; }
    public String getTagNo() { return tagNo; }
    public String getHallmarkNo() { return hallmarkNo; }
    public BigDecimal getGrossWeight() { return grossWeight; }
    public String getStatus() { return status; }
    public Product getProduct() { return product; }
    public Metal getMetal() { return metal; }
    public ArrayList<ItemStone> getStones() { return new ArrayList<>(stones); }

    @Override public String toString() { return tagNo + " - " + product.getName(); }
}
