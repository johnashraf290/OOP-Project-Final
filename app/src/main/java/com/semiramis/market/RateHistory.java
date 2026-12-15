package com.semiramis.market;

import java.math.BigDecimal;
import java.util.ArrayList;

/** A second observer: keeps the last few rates per metal so the dashboard can chart them. */
public class RateHistory implements RateListener {
    private final int capacity;
    // metalIds.get(i) owns the list of rates series.get(i)
    private final ArrayList<Integer> metalIds = new ArrayList<>();
    private final ArrayList<ArrayList<BigDecimal>> series = new ArrayList<>();

    public RateHistory(int capacity) { this.capacity = capacity; }

    @Override public synchronized void rateChanged(RateChange c) {
        add(c.getMetal().getId(), c.getNewRate());
    }

    /** Record the starting rate so a chart has a first point before anything moves. */
    public synchronized void seed(int metalId, BigDecimal rate) {
        if (!metalIds.contains(metalId)) add(metalId, rate);
    }

    /** A copy of the saved rates of one metal, oldest first. */
    public synchronized ArrayList<BigDecimal> ratesFor(int metalId) {
        int i = metalIds.indexOf(metalId);
        if (i == -1) return new ArrayList<>();
        return new ArrayList<>(series.get(i));
    }

    private void add(int metalId, BigDecimal rate) {
        int i = metalIds.indexOf(metalId);
        if (i == -1) {
            metalIds.add(metalId);
            series.add(new ArrayList<>());
            i = metalIds.size() - 1;
        }
        ArrayList<BigDecimal> rates = series.get(i);
        rates.add(rate);
        while (rates.size() > capacity) rates.remove(0);     // drop the oldest
    }
}
