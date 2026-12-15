package com.semiramis.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/** The headline numbers of the dashboard. */
public class Kpis {
    private final BigDecimal revenue;
    private final int invoices;
    private final BigDecimal averageInvoice;
    private final BigDecimal commissionOwed;
    private final LocalDate bestDay;       // null when there are no sales

    public Kpis(BigDecimal revenue, int invoices, BigDecimal averageInvoice, BigDecimal commissionOwed, LocalDate bestDay) {
        this.revenue = revenue;
        this.invoices = invoices;
        this.averageInvoice = averageInvoice;
        this.commissionOwed = commissionOwed;
        this.bestDay = bestDay;
    }

    public BigDecimal getRevenue() { return revenue; }
    public int getInvoices() { return invoices; }
    public BigDecimal getAverageInvoice() { return averageInvoice; }
    public BigDecimal getCommissionOwed() { return commissionOwed; }
    public LocalDate getBestDay() { return bestDay; }
}
