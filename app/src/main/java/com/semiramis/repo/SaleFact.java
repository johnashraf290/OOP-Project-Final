package com.semiramis.repo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One invoice, flattened for analytics (the agency is null for walk-ins and independent groups). */
public class SaleFact {
    private final String invoiceNo;
    private final LocalDate date;
    private final String customerType;
    private final String agency;
    private final BigDecimal grandTotal;
    private final BigDecimal commission;

    public SaleFact(String invoiceNo, LocalDate date, String customerType, String agency,
                    BigDecimal grandTotal, BigDecimal commission) {
        this.invoiceNo = invoiceNo;
        this.date = date;
        this.customerType = customerType;
        this.agency = agency;
        this.grandTotal = grandTotal;
        this.commission = commission;
    }

    public String getInvoiceNo() { return invoiceNo; }
    public LocalDate getDate() { return date; }
    public String getCustomerType() { return customerType; }
    public String getAgency() { return agency; }
    public BigDecimal getGrandTotal() { return grandTotal; }
    public BigDecimal getCommission() { return commission; }
}
