package com.semiramis;

import com.semiramis.model.*;
import com.semiramis.model.Currency;
import com.semiramis.repo.*;
import com.semiramis.repo.jdbc.JdbcProductRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** Shared fixtures and in-memory fakes so the logic can be tested without SQL Server. */
final class TestData {
    private TestData() { }

    static final Metal GOLD_18K = new Metal(1, "Yellow Gold", "18K", 750,
            new BigDecimal("3900"), new BigDecimal("3700"), LocalDate.of(2026, 12, 1));

    static Employee cashier() {
        return new Employee(3, "Sara", "Ibrahim", "29908081201113", Employee.CASHIER, new BigDecimal("7000"), null);
    }
    static Employee goldsmith() {
        return new Employee(4, "Mina", "Girgis", "29203031201114", Employee.GOLDSMITH, new BigDecimal("12000"), null);
    }
    static Customer vip() {
        return new Customer(4, "Dina", "Farouk", Customer.VIP, "Egyptian", null, "29005051201235");
    }
    static Customer tourist() {
        return new Customer(1, "Hans", "Becker", Customer.TOURIST, "German", "C01X00T47", null);
    }
    static Product papyrus() {
        return JdbcProductRepository.build(6, "PP-SCRL-006", "Papyrus Scroll", Product.PAPYRUS,
                new BigDecimal("350"), new BigDecimal("50"), "40x60", "Natural");
    }
    static Product goldRingProduct() {
        return JdbcProductRepository.build(1, "GJ-RING-001", "Cartouche Gold Ring", Product.GOLD_JEWELRY,
                BigDecimal.ZERO, BigDecimal.ZERO, "7", "Yellow");
    }
    /** 6.25 g gross with 0.45 ct of diamonds (0.09 g) -> 6.16 g net. */
    static JewelryItem ring() {
        JewelryItem j = new JewelryItem(1, "TAG-0001", "EAA-18-1001", new BigDecimal("6.250"),
                JewelryItem.IN_SHOWCASE, goldRingProduct(), GOLD_18K);
        j.addStone(new ItemStone(1, "Diamond", new BigDecimal("0.300"), "VS2", "D-F"));
        j.addStone(new ItemStone(2, "Diamond", new BigDecimal("0.150"), "VVS1", "D-F"));
        return j;
    }
    static ExchangeRateTable rates() {
        ExchangeRateTable t = new ExchangeRateTable();
        t.put("USD", new BigDecimal("48.5"));
        t.put("EUR", new BigDecimal("52.3"));
        return t;
    }

    /** In-memory stand-ins for the four repositories the SaleService needs. */
    static class FakeStore {
        final Map<String, JewelryItem> items = new HashMap<>();
        final List<Sale> savedSales = new ArrayList<>();
        final ArrayList<Product> products = new ArrayList<>(List.of(papyrus(), goldRingProduct()));

        FakeStore() { items.put("TAG-0001", ring()); }

        final SaleRepository sales = new SaleRepository() {
            @Override public int countAll() { return savedSales.size(); }
            @Override public void save(Sale sale) {
                for (SaleLine l : sale.getLines()) {
                    if (l.getTagNo() != null) items.get(l.getTagNo()).markSold();   // mirrors the DB's atomic guard
                }
                savedSales.add(sale);
            }
        };
        final JewelryRepository jewelry = new JewelryRepository() {
            @Override public JewelryItem findByTag(String t) { return items.get(t); }
            @Override public ArrayList<JewelryItem> findAll() { return new ArrayList<>(items.values()); }
            @Override public void updateStatus(JewelryItem item) { }
        };
        final ProductRepository productRepo = new ProductRepository() {
            @Override public ArrayList<Product> findAll() { return products; }
            @Override public Product findBySku(String sku) {
                for (Product p : products) if (p.getSku().equals(sku)) return p;
                return null;
            }
        };
        final RateRepository rateRepo = new RateRepository() {
            @Override public ArrayList<Currency> currencies() { return new ArrayList<>(List.of(new Currency("EGP", "Egyptian Pound"))); }
            @Override public ExchangeRateTable latestRates() { return rates(); }
        };

        com.semiramis.service.SaleService service() {
            return new com.semiramis.service.SaleService(sales, jewelry, productRepo, rateRepo);
        }

        com.semiramis.service.SaleService service(com.semiramis.market.GoldRateFeed feed) {
            return new com.semiramis.service.SaleService(sales, jewelry, productRepo, rateRepo,
                    com.semiramis.pricing.BestOfDiscount.standard(), feed);
        }
    }
}
