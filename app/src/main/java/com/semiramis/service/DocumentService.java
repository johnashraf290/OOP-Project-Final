package com.semiramis.service;

import com.semiramis.document.Certificate;
import com.semiramis.document.CertificateDocument;
import com.semiramis.document.ReceiptDocument;
import com.semiramis.exception.ItemNotAvailableException;
import com.semiramis.exception.ValidationException;
import com.semiramis.model.JewelryItem;
import com.semiramis.model.Sale;
import com.semiramis.model.SaleLine;
import com.semiramis.repo.JewelryRepository;
import com.semiramis.repo.RateRepository;
import java.io.File;
import java.util.ArrayList;

/** Builds the receipt and the certificates of a finished sale and saves them as PDF files. */
public class DocumentService {
    private final JewelryRepository jewelry;
    private final RateRepository rates;

    public DocumentService(JewelryRepository jewelry, RateRepository rates) {
        this.jewelry = jewelry;
        this.rates = rates;
    }

    public ReceiptDocument receipt(Sale sale) {
        requireLines(sale);
        return new ReceiptDocument(sale, rates.latestRates());
    }

    /** One certificate per tagged gold or silver piece; souvenirs have none. */
    public CertificateDocument certificates(Sale sale) {
        requireLines(sale);
        ArrayList<Certificate> list = new ArrayList<>();
        for (SaleLine l : sale.getLines()) {
            if (!l.isWeightPriced() || l.getTagNo() == null) continue;
            JewelryItem item = jewelry.findByTag(l.getTagNo());
            if (item == null) throw new ItemNotAvailableException("No jewelry item with tag " + l.getTagNo());
            String buyer = sale.getCustomer() == null ? null : sale.getCustomer().getFullName();
            list.add(new Certificate(sale.getInvoiceNo(), sale.getDate().toLocalDate(), buyer, item,
                    l.getWeightG(), l.getAppliedRate()));
        }
        if (list.isEmpty())
            throw new ValidationException("This invoice has no gold or silver pieces, so there is nothing to certify");
        return new CertificateDocument(list);
    }

    public File saveReceipt(Sale sale, File dir) {
        return receipt(sale).saveTo(dir, "Receipt-" + sale.getInvoiceNo() + ".pdf");
    }

    public File saveCertificates(Sale sale, File dir) {
        return certificates(sale).saveTo(dir, "Certificates-" + sale.getInvoiceNo() + ".pdf");
    }

    private static void requireLines(Sale sale) {
        if (sale == null || sale.getLines().isEmpty()) throw new ValidationException("There is no invoice to print");
    }
}
