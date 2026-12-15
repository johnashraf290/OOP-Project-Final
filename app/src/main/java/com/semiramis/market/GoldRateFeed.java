package com.semiramis.market;

import com.semiramis.exception.ValidationException;
import com.semiramis.model.Metal;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

/**
 * Observer pattern - the SUBJECT. It holds today's live sell rate per metal and tells every
 * registered {@link RateListener} when a rate moves. The METALS table keeps the official daily
 * rate; this feed only overrides it in memory while the shop is open.
 *
 * The rate thread and the menu thread both use this object, so the methods that touch the
 * lists are {@code synchronized}: only one thread at a time may be inside them.
 */
public class GoldRateFeed {
    // two parallel lists: metalIds.get(i) has the live rate liveRates.get(i)
    private final ArrayList<Integer> metalIds = new ArrayList<>();
    private final ArrayList<BigDecimal> liveRates = new ArrayList<>();
    private final ArrayList<RateListener> listeners = new ArrayList<>();

    public synchronized void addListener(RateListener l) { listeners.add(l); }
    public synchronized void removeListener(RateListener l) { listeners.remove(l); }

    /** The rate to use right now: the live one if a change was published, else the database rate. */
    public synchronized BigDecimal sellRate(Metal m) {
        int i = metalIds.indexOf(m.getId());          // autoboxing: int -> Integer
        if (i == -1) return m.getSellPerGram();
        return liveRates.get(i);
    }

    /** The same metal carrying the live rate, ready to be handed to {@code Product.quote}. */
    public Metal priced(Metal m) {
        BigDecimal rate = sellRate(m);
        if (rate.compareTo(m.getSellPerGram()) == 0) return m;
        return new Metal(m, rate);                     // copy constructor
    }

    /** Set a new rate and notify the observers. Publishing the same rate again does nothing. */
    public void publish(Metal m, BigDecimal newRate) {
        if (newRate == null) throw new ValidationException("Gold rate is required");
        if (newRate.signum() <= 0) throw new ValidationException("Gold rate must be positive");
        BigDecimal rate = newRate.setScale(2, RoundingMode.HALF_UP);
        RateChange change;
        ArrayList<RateListener> toTell;
        synchronized (this) {
            BigDecimal old = sellRate(m);
            if (old.compareTo(rate) == 0) return;
            int i = metalIds.indexOf(m.getId());
            if (i == -1) {
                metalIds.add(m.getId());
                liveRates.add(rate);
            } else {
                liveRates.set(i, rate);
            }
            change = new RateChange(m, old, rate);
            toTell = new ArrayList<>(listeners);       // copy, so listeners run outside the lock
        }
        for (RateListener l : toTell) {
            try {
                l.rateChanged(change);
            } catch (RuntimeException e) {             // one broken observer must not silence the others
                System.err.println("Rate listener failed: " + e.getMessage());
            }
        }
    }
}
