package com.semiramis.tui;

import com.semiramis.market.GoldRateFeed;
import com.semiramis.market.RateChange;
import com.semiramis.market.RateListener;
import com.semiramis.market.RateTicker;
import com.semiramis.model.Metal;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Live gold rates for the text UI: an Observer of the feed that remembers the last move of each
 * metal (shown in the status line above every menu), plus the background thread that moves the
 * rates while the live feed is ON.
 */
final class RatesBoard implements RateListener {
    private final GoldRateFeed feed;
    private final ArrayList<Metal> metals = new ArrayList<>();
    private final String problem;                                  // why rates are unavailable, or null
    private final BigDecimal[] lastDelta;                          // lastDelta[i] is the last move of metals.get(i)
    private final RateTicker ticker;
    private Thread tickerThread;                                   // null while the live feed is off

    RatesBoard(AppContext ctx) {
        this.feed = ctx.goldFeed;
        String error = null;
        try {
            // one entry per metal: if the seed was run more than once, keep the first row (the one stock refers to)
            for (Metal m : ctx.metals.findAll()) {
                if (!containsStandard(m)) metals.add(m);
            }
        } catch (RuntimeException e) {                             // no database yet: the app must still open
            error = e.getMessage();
        }
        this.problem = error;
        this.lastDelta = new BigDecimal[metals.size()];
        for (int i = 0; i < lastDelta.length; i++) lastDelta[i] = BigDecimal.ZERO;
        for (Metal m : metals) ctx.rateHistory.seed(m.getId(), feed.sellRate(m));
        feed.addListener(this);
        ticker = new RateTicker(feed, metals);
    }

    private boolean containsStandard(Metal m) {
        for (Metal x : metals) {
            if (x.sameStandard(m)) return true;
        }
        return false;
    }

    ArrayList<Metal> metals() { return new ArrayList<>(metals); }

    /** Called by the feed (on the ticker thread) every time a rate moves. */
    @Override public synchronized void rateChanged(RateChange c) {
        for (int i = 0; i < metals.size(); i++) {
            if (metals.get(i).getId() == c.getMetal().getId()) lastDelta[i] = c.delta();
        }
    }

    synchronized boolean isLive() { return tickerThread != null; }

    synchronized void startLive() {
        if (tickerThread != null || metals.isEmpty()) return;
        tickerThread = ticker.start();
    }

    synchronized void stopLive() {
        if (tickerThread == null) return;
        tickerThread.interrupt();         // wakes the thread from sleep(), so its loop ends
        tickerThread = null;
    }

    /** The strip shown above every menu, like the rates bar of a shop screen. */
    synchronized String statusLine(Console console) {
        if (problem != null) return console.yellow("Gold rates unavailable: " + problem);
        if (metals.isEmpty()) return console.dim("No metal rates in the database");
        StringBuilder sb = new StringBuilder("Gold (EGP/g): ");
        for (int i = 0; i < metals.size(); i++) {
            Metal m = metals.get(i);
            BigDecimal d = lastDelta[i];
            sb.append(m).append(' ').append(String.format(Locale.US, "%,.2f", feed.sellRate(m)));
            if (d.signum() > 0) sb.append(console.green(" +" + d.toPlainString()));
            else if (d.signum() < 0) sb.append(console.red(" " + d.toPlainString()));
            sb.append("   ");
        }
        sb.append(tickerThread != null ? console.green("[LIVE]") : console.dim("[live feed off]"));
        return sb.toString();
    }
}
