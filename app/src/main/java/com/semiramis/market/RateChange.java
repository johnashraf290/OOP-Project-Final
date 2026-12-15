package com.semiramis.market;

import com.semiramis.model.Metal;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** What an observer is told when a gram rate moves. */
public class RateChange {
    private final Metal metal;
    private final BigDecimal oldRate;
    private final BigDecimal newRate;
    private final LocalDateTime at;

    public RateChange(Metal metal, BigDecimal oldRate, BigDecimal newRate) {
        this.metal = metal;
        this.oldRate = oldRate;
        this.newRate = newRate;
        this.at = LocalDateTime.now();
    }

    public BigDecimal delta() { return newRate.subtract(oldRate); }
    public boolean isUp() { return delta().signum() > 0; }

    public Metal getMetal() { return metal; }
    public BigDecimal getOldRate() { return oldRate; }
    public BigDecimal getNewRate() { return newRate; }
    public LocalDateTime getAt() { return at; }
}
