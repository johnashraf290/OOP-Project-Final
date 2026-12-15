package com.semiramis.document;

import com.semiramis.model.JewelryItem;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Everything printed on one certificate of authenticity. */
public class Certificate {
    private final String invoiceNo;
    private final LocalDate soldOn;
    private final String issuedTo;          // null for a walk-in customer
    private final JewelryItem item;
    private final BigDecimal netWeightG;
    private final BigDecimal ratePerGram;

    public Certificate(String invoiceNo, LocalDate soldOn, String issuedTo, JewelryItem item,
                       BigDecimal netWeightG, BigDecimal ratePerGram) {
        this.invoiceNo = invoiceNo;
        this.soldOn = soldOn;
        this.issuedTo = issuedTo;
        this.item = item;
        this.netWeightG = netWeightG;
        this.ratePerGram = ratePerGram;
    }

    public String getInvoiceNo() { return invoiceNo; }
    public LocalDate getSoldOn() { return soldOn; }
    public String getIssuedTo() { return issuedTo; }
    public JewelryItem getItem() { return item; }
    public BigDecimal getNetWeightG() { return netWeightG; }
    public BigDecimal getRatePerGram() { return ratePerGram; }
}
