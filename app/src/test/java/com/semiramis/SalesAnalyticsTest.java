package com.semiramis;

import static org.junit.jupiter.api.Assertions.*;

import com.semiramis.repo.LineFact;
import com.semiramis.repo.SaleFact;
import com.semiramis.service.Kpis;
import com.semiramis.service.Total;
import com.semiramis.service.SalesAnalytics;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SalesAnalyticsTest {
    private static final LocalDate D1 = LocalDate.of(2026, 12, 1), D2 = LocalDate.of(2026, 12, 2);

    private static BigDecimal n(String s) { return new BigDecimal(s); }

    private static <K> List<K> keys(ArrayList<Total<K>> totals) {
        List<K> out = new ArrayList<>();
        for (Total<K> t : totals) out.add(t.getKey());
        return out;
    }

    private static SaleFact sale(String inv, LocalDate d, String type, String agency, String total, String commission) {
        return new SaleFact(inv, d, type, agency, n(total), n(commission));
    }
    private static LineFact line(String inv, LocalDate d, String cat, String product, String total) {
        return new LineFact(inv, d, cat, product, BigDecimal.ZERO, n(total));
    }

    private final SalesAnalytics a = new SalesAnalytics(
            new ArrayList<>(List.of(sale("A", D1, "International Tourist", "Nile Dreams", "1000", "80"),
                    sale("B", D1, "Local", null, "500", "0"),
                    sale("C", D2, "VIP", "Pharaoh", "3000", "300"),
                    sale("D", D2, "Walk-in", "Nile Dreams", "500", "40"))),
            new ArrayList<>(List.of(line("A", D1, "Gold Jewelry", "Ring", "1000"),
                    line("B", D1, "Papyrus", "Scroll", "500"),
                    line("C", D2, "Gold Jewelry", "Chain", "2000"),
                    line("C", D2, "Silver", "Bracelet", "1000"),
                    line("D", D2, "Papyrus", "Scroll", "500"))));

    @Test void kpisAddUpTheInvoices() {
        Kpis k = a.kpis();
        assertEquals(n("5000"), k.getRevenue());
        assertEquals(4, k.getInvoices());
        assertEquals(n("1250.00"), k.getAverageInvoice());
        assertEquals(n("420"), k.getCommissionOwed());
        assertEquals(D2, k.getBestDay());
    }

    @Test void dailyRevenueIsGroupedAndSortedByDate() {
        assertEquals(List.of(D1, D2), keys(a.dailyRevenue()));
        assertEquals(n("1500"), SalesAnalytics.amountOf(a.dailyRevenue(), D1));
        assertEquals(n("3500"), SalesAnalytics.amountOf(a.dailyRevenue(), D2));
    }

    @Test void categoriesAreSortedBiggestFirst() {
        // Papyrus (500 + 500) ties with Silver (1000): alphabetical order decides
        assertEquals(List.of("Gold Jewelry", "Papyrus", "Silver"), keys(a.revenueByCategory()));
        assertEquals(n("3000"), SalesAnalytics.amountOf(a.revenueByCategory(), "Gold Jewelry"));
        assertEquals(n("1000"), SalesAnalytics.amountOf(a.revenueByCategory(), "Papyrus"));
    }

    @Test void commissionSkipsSalesWithoutAnAgency() {
        assertEquals(2, a.commissionByAgency().size());
        assertEquals(n("120"), SalesAnalytics.amountOf(a.commissionByAgency(), "Nile Dreams"));
        assertEquals(List.of("Pharaoh", "Nile Dreams"), keys(a.commissionByAgency()));
    }

    @Test void topProductsMergesLinesOfTheSameProductHonoursTheLimitAndBreaksTiesByName() {
        // Ring, Bracelet and the merged Scroll all earned 1000: alphabetical order decides
        assertEquals(List.of("Chain", "Bracelet"), keys(a.topProducts(2)));
        assertEquals(n("1000"), SalesAnalytics.amountOf(a.topProducts(10), "Scroll"));
    }

    @Test void emptyShopGivesZerosNotErrors() {
        SalesAnalytics empty = new SalesAnalytics(new ArrayList<>(), new ArrayList<>());
        assertEquals(BigDecimal.ZERO, empty.kpis().getAverageInvoice());
        assertEquals(null, empty.kpis().getBestDay());
        assertTrue(empty.dailyRevenue().isEmpty());
    }
}
