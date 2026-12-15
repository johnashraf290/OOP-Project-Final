package com.semiramis.repo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One invoice line, flattened for analytics (total is before the invoice-level discount). */
public class LineFact {
    private final String invoiceNo;
    private final LocalDate date;
    private final String category;
    private final String product;
    private final BigDecimal weightG;
    private final BigDecimal total;

    public LineFact(String invoiceNo, LocalDate date, String category, String product,
                    BigDecimal weightG, BigDecimal total) {
        this.invoiceNo = invoiceNo;
        this.date = date;
        this.category = category;
        this.product = product;
        this.weightG = weightG;
        this.total = total;
    }

    public String getInvoiceNo() { return invoiceNo; }
    public LocalDate getDate() { return date; }
    public String getCategory() { return category; }
    public String getProduct() { return product; }
    public BigDecimal getWeightG() { return weightG; }
    public BigDecimal getTotal() { return total; }
}
