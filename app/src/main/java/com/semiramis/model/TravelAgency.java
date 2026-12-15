package com.semiramis.model;

import com.semiramis.exception.ValidationException;
import java.math.BigDecimal;

public class TravelAgency {
    private final int id;
    private final String name;
    private final String contactPerson;
    private final BigDecimal commissionRate;     // percent, 0..100

    public TravelAgency(int id, String name, String contactPerson, BigDecimal commissionRate) {
        if (commissionRate == null)
            throw new ValidationException("Commission rate is required");
        if (commissionRate.signum() < 0 || commissionRate.compareTo(new BigDecimal("100")) > 0)
            throw new ValidationException("Commission must be between 0 and 100 percent");
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.commissionRate = commissionRate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getContactPerson() { return contactPerson; }
    public BigDecimal getCommissionRate() { return commissionRate; }

    @Override public String toString() { return name; }
}
