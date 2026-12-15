package com.semiramis.model;
import com.semiramis.exception.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Metal {
    private final int id;
    private final String name;
    private final String purityGrade;
    private final int fineness;
    private final BigDecimal sellPerGram;
    private final BigDecimal buyPerGram;
    private final LocalDate effectiveDate;

    public Metal(int id, String name, String purityGrade, int fineness,
                 BigDecimal sellPerGram, BigDecimal buyPerGram, LocalDate effectiveDate) {
        if (buyPerGram.compareTo(sellPerGram) > 0)
            throw new ValidationException("Buy rate cannot exceed sell rate");
        this.id = id;
        this.name = name;
        this.purityGrade = purityGrade;
        this.fineness = fineness;
        this.sellPerGram = sellPerGram;
        this.buyPerGram = buyPerGram;
        this.effectiveDate = effectiveDate;
    }

    /** Copy constructor: an exact copy of another metal. */
    public Metal(Metal other) {
        this(other.id, other.name, other.purityGrade, other.fineness,
             other.sellPerGram, other.buyPerGram, other.effectiveDate);
    }

    /** Copy constructor with a new sell rate (the buy rate can never exceed it). */
    public Metal(Metal other, BigDecimal newSell) {
        this(other.id, other.name, other.purityGrade, other.fineness,
             checkRate(newSell), other.buyPerGram.min(newSell), LocalDate.now());
    }

    private static BigDecimal checkRate(BigDecimal rate) {
        if (rate == null) throw new ValidationException("Gold rate is required");
        if (rate.signum() <= 0) throw new ValidationException("Gold rate must be positive");
        return rate;
    }

    /** Same metal standard (same row in METALS), whatever the rate. */
    public boolean sameStandard(Metal other) {
        return other != null && name.equals(other.name) && purityGrade.equals(other.purityGrade);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPurityGrade() { return purityGrade; }
    public int getFineness() { return fineness; }
    public BigDecimal getSellPerGram() { return sellPerGram; }
    public BigDecimal getBuyPerGram() { return buyPerGram; }
    public LocalDate getEffectiveDate() { return effectiveDate; }

    @Override public String toString() { return name + " " + purityGrade; }
}