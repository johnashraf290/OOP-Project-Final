package com.semiramis.service;

import com.semiramis.repo.AnalyticsRepository;
import com.semiramis.repo.LineFact;
import com.semiramis.repo.SaleFact;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Turns flat facts into the numbers the dashboard shows. Plain loops over a copy of the data:
 * no UI and no SQL, so every figure is unit-tested.
 */
public class SalesAnalytics {
    private final ArrayList<SaleFact> sales;
    private final ArrayList<LineFact> lines;

    public SalesAnalytics(ArrayList<SaleFact> sales, ArrayList<LineFact> lines) {
        this.sales = new ArrayList<>(sales);
        this.lines = new ArrayList<>(lines);
    }

    public static SalesAnalytics load(AnalyticsRepository repo) {
        return new SalesAnalytics(repo.sales(), repo.lines());
    }

    public Kpis kpis() {
        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal commission = BigDecimal.ZERO;
        for (SaleFact s : sales) {
            revenue = revenue.add(s.getGrandTotal());
            commission = commission.add(s.getCommission());
        }
        BigDecimal average = BigDecimal.ZERO;
        if (!sales.isEmpty()) average = revenue.divide(BigDecimal.valueOf(sales.size()), 2, RoundingMode.HALF_UP);

        LocalDate best = null;
        BigDecimal bestAmount = null;
        for (Total<LocalDate> day : dailyRevenue()) {
            if (bestAmount == null || day.getAmount().compareTo(bestAmount) > 0) {
                bestAmount = day.getAmount();
                best = day.getKey();
            }
        }
        return new Kpis(revenue, sales.size(), average, commission, best);
    }

    /** Revenue per calendar day, oldest first. */
    public ArrayList<Total<LocalDate>> dailyRevenue() {
        ArrayList<Total<LocalDate>> days = new ArrayList<>();
        for (SaleFact s : sales) addTo(days, s.getDate(), s.getGrandTotal());
        // sort by date, oldest first (selection sort)
        for (int i = 0; i < days.size() - 1; i++) {
            int min = i;
            for (int j = i + 1; j < days.size(); j++) {
                if (days.get(j).getKey().isBefore(days.get(min).getKey())) min = j;
            }
            swap(days, i, min);
        }
        return days;
    }

    /** Gross line revenue per product category (before invoice discounts), biggest first. */
    public ArrayList<Total<String>> revenueByCategory() {
        ArrayList<Total<String>> out = new ArrayList<>();
        for (LineFact l : lines) addTo(out, l.getCategory(), l.getTotal());
        return biggestFirst(out);
    }

    /** Commission owed per travel agency; walk-ins and independent groups are left out. */
    public ArrayList<Total<String>> commissionByAgency() {
        ArrayList<Total<String>> out = new ArrayList<>();
        for (SaleFact s : sales) {
            if (s.getAgency() != null) addTo(out, s.getAgency(), s.getCommission());
        }
        return biggestFirst(out);
    }

    public ArrayList<Total<String>> revenueByCustomerType() {
        ArrayList<Total<String>> out = new ArrayList<>();
        for (SaleFact s : sales) addTo(out, s.getCustomerType(), s.getGrandTotal());
        return biggestFirst(out);
    }

    /** The n products that earned the most, biggest first. */
    public ArrayList<Total<String>> topProducts(int n) {
        ArrayList<Total<String>> all = new ArrayList<>();
        for (LineFact l : lines) addTo(all, l.getProduct(), l.getTotal());
        biggestFirst(all);
        while (all.size() > n) all.remove(all.size() - 1);
        return all;
    }

    /** The amount of one key inside a list of totals, or null if it is not there. */
    public static <K> BigDecimal amountOf(ArrayList<Total<K>> totals, K key) {
        for (Total<K> t : totals) {
            if (t.getKey().equals(key)) return t.getAmount();
        }
        return null;
    }

    // ---- generic helpers: they work for Total<String> and Total<LocalDate> alike

    /** Adds the amount to the total with this key, creating it the first time. */
    private static <K> void addTo(ArrayList<Total<K>> totals, K key, BigDecimal amount) {
        for (Total<K> t : totals) {
            if (t.getKey().equals(key)) {
                t.add(amount);
                return;
            }
        }
        totals.add(new Total<>(key, amount));
    }

    /** Sort by amount, biggest first; equal amounts are ordered by key so the result is always the same. */
    private static <K> ArrayList<Total<K>> biggestFirst(ArrayList<Total<K>> totals) {
        for (int i = 0; i < totals.size() - 1; i++) {
            int best = i;
            for (int j = i + 1; j < totals.size(); j++) {
                if (comesFirst(totals.get(j), totals.get(best))) best = j;
            }
            swap(totals, i, best);
        }
        return totals;
    }

    private static <K> boolean comesFirst(Total<K> a, Total<K> b) {
        int byAmount = a.getAmount().compareTo(b.getAmount());
        if (byAmount != 0) return byAmount > 0;
        return a.getKey().toString().compareTo(b.getKey().toString()) < 0;     // same amount: alphabetical
    }

    private static <T> void swap(ArrayList<T> list, int i, int j) {
        T tmp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, tmp);
    }
}
