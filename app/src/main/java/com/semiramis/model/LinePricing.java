package com.semiramis.model;

import java.math.BigDecimal;

/** The three numbers stored on a sale line: weight, gram rate, making charge. */
public class LinePricing {
    private final BigDecimal weightG;
    private final BigDecimal appliedRate;
    private final BigDecimal makingCharge;

    public LinePricing(BigDecimal weightG, BigDecimal appliedRate, BigDecimal makingCharge) {
        this.weightG = weightG;
        this.appliedRate = appliedRate;
        this.makingCharge = makingCharge;
    }

    public BigDecimal getWeightG() { return weightG; }
    public BigDecimal getAppliedRate() { return appliedRate; }
    public BigDecimal getMakingCharge() { return makingCharge; }
}
