package com.semiramis.service;

import com.semiramis.exception.InvalidPaymentException;
import com.semiramis.exception.ItemNotAvailableException;
import com.semiramis.exception.ValidationException;
import com.semiramis.market.GoldRateFeed;
import com.semiramis.model.Customer;
import com.semiramis.model.Employee;
import com.semiramis.model.ExchangeRateTable;
import com.semiramis.model.JewelryItem;
import com.semiramis.model.LinePricing;
import com.semiramis.model.Money;
import com.semiramis.model.Payment;
import com.semiramis.model.PaymentMethod;
import com.semiramis.model.Product;
import com.semiramis.model.Sale;
import com.semiramis.model.SaleLine;
import com.semiramis.model.Visit;
import com.semiramis.pricing.BestOfDiscount;
import com.semiramis.pricing.DiscountPolicy;
import com.semiramis.repo.JewelryRepository;
import com.semiramis.repo.ProductRepository;
import com.semiramis.repo.RateRepository;
import com.semiramis.repo.SaleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

/** Application logic for the point of sale: build an invoice, take payments, check out. */
public class SaleService {
    private final SaleRepository sales;
    private final JewelryRepository jewelry;
    private final ProductRepository products;
    private final RateRepository rateRepo;
    private final DiscountPolicy discountPolicy;
    private final GoldRateFeed feed;
    private ExchangeRateTable rates;

    // three overloaded constructors, each one chaining to the next with this(...)
    public SaleService(SaleRepository sales, JewelryRepository jewelry, ProductRepository products,
                       RateRepository rateRepo, DiscountPolicy discountPolicy, GoldRateFeed feed) {
        this.sales = sales;
        this.jewelry = jewelry;
        this.products = products;
        this.rateRepo = rateRepo;
        this.discountPolicy = discountPolicy;
        this.feed = feed;
    }

    public SaleService(SaleRepository sales, JewelryRepository jewelry, ProductRepository products,
                       RateRepository rateRepo, DiscountPolicy discountPolicy) {
        this(sales, jewelry, products, rateRepo, discountPolicy, new GoldRateFeed());
    }

    public SaleService(SaleRepository sales, JewelryRepository jewelry, ProductRepository products, RateRepository rateRepo) {
        this(sales, jewelry, products, rateRepo, BestOfDiscount.standard());
    }

    public Sale startSale(Employee cashier, Customer customer, Visit visit) {
        rates = rateRepo.latestRates();                       // currency rates are fixed for the whole sale
        String invoiceNo = String.format("INV-%d-%04d", LocalDate.now().getYear(), sales.countAll() + 1);
        return new Sale(invoiceNo, cashier, customer, visit);
    }

    public ExchangeRateTable rates() { return rates; }

    /** Add a tagged jewelry piece: priced by its NET metal weight at the live gram rate. */
    public SaleLine addJewelryLine(Sale sale, String tagNo) {
        if (tagNo == null || tagNo.isBlank()) throw new ValidationException("Enter the item's tag number");
        String tag = tagNo.trim();
        for (SaleLine l : sale.getLines()) {
            if (tag.equalsIgnoreCase(l.getTagNo()))
                throw new ItemNotAvailableException("Item " + tag + " is already on this invoice");
        }
        JewelryItem item = jewelry.findByTag(tag);
        if (item == null) throw new ItemNotAvailableException("No jewelry item with tag " + tag);
        if (!item.getStatus().equals(JewelryItem.IN_SHOWCASE))
            throw new ItemNotAvailableException("Item " + tag + " is " + item.getStatus());
        LinePricing q = item.getProduct().quote(item.netMetalWeight(), feed.priced(item.getMetal()));
        SaleLine line = new SaleLine(item.getProduct(), item.getTagNo(), 1, q, item.getMetal());
        sale.addLine(line);
        sale.applyDiscount(discountPolicy);
        return line;
    }

    /** Add a fixed-price souvenir by SKU. Weight-priced products must be added by tag instead. */
    public SaleLine addProductLine(Sale sale, String sku, int qty) {
        Product p = products.findBySku(sku == null ? "" : sku.trim());
        if (p == null) throw new ValidationException("No product with SKU " + sku);
        if (p.soldByWeight()) throw new ValidationException(p.getName() + " is sold by weight - add it by its tag number");
        SaleLine line = new SaleLine(p, null, qty, p.quote(BigDecimal.ZERO, null));
        sale.addLine(line);
        sale.applyDiscount(discountPolicy);
        return line;
    }

    /**
     * Follow the live gold rate: re-quote every weight-priced line and re-apply the discount.
     * Once the customer has started paying, prices are locked and this does nothing.
     */
    public boolean repriceOpenLines(Sale sale) {
        if (sale.isPriceLocked()) return false;
        boolean changed = false;
        ArrayList<SaleLine> lines = sale.getLines();
        for (int i = 0; i < lines.size(); i++) {
            SaleLine old = lines.get(i);
            if (!old.isWeightPriced()) continue;
            SaleLine fresh = old.repricedAt(feed.sellRate(old.getMetal()));
            if (fresh != old) {                       // a new object means the rate really changed
                sale.replaceLine(i, fresh);
                changed = true;
            }
        }
        if (changed) sale.applyDiscount(discountPolicy);
        return changed;
    }

    public GoldRateFeed rateFeed() { return feed; }

    public void removeLine(Sale sale, SaleLine line) {
        sale.removeLine(line);
        sale.applyDiscount(discountPolicy);
    }

    public Payment pay(Sale sale, String methodLabel, String currency, BigDecimal amount) {
        Payment p = new Payment(PaymentMethod.fromLabel(methodLabel), Money.of(amount, currency), rates);
        sale.addPayment(p);
        return p;
    }

    public void checkout(Sale sale) {
        if (!sale.isSettled())
            throw new InvalidPaymentException("Invoice is not fully paid. Balance due: " + sale.balanceDue());
        sales.save(sale);
    }
}
