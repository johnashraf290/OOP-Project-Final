package com.semiramis.market;

import com.semiramis.model.Metal;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Random;

/**
 * Simulates the gold market. Each tick moves every rate by up to +-stepPercent, never drifting
 * more than +-driftPercent away from the database rate, and publishes it to the feed.
 * It implements Runnable, so it can run in its own Thread while the menus keep working.
 */
public class RateTicker implements Runnable {
    private final GoldRateFeed feed;
    private final ArrayList<Metal> metals;
    private final Random random;
    private final double stepPercent;
    private final double driftPercent;
    private final long everyMillis;

    public RateTicker(GoldRateFeed feed, ArrayList<Metal> metals, Random random,
                      double stepPercent, double driftPercent, long everyMillis) {
        this.feed = feed;
        this.metals = new ArrayList<>(metals);
        this.random = random;
        this.stepPercent = stepPercent;
        this.driftPercent = driftPercent;
        this.everyMillis = everyMillis;
    }

    /** Default settings: 0.25% steps, 1.5% band, every 3 seconds. Constructor chaining with this(...). */
    public RateTicker(GoldRateFeed feed, ArrayList<Metal> metals) {
        this(feed, metals, new Random(), 0.25, 1.5, 3000);
    }

    /** One step for every metal. */
    public void tick() {
        for (Metal m : metals) {
            feed.publish(m, nextRate(m, feed.sellRate(m)));
        }
    }

    BigDecimal nextRate(Metal metal, BigDecimal current) {
        double step = (random.nextDouble() * 2 - 1) * stepPercent / 100.0;
        BigDecimal moved = current.multiply(BigDecimal.valueOf(1 + step)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal base = metal.getSellPerGram();
        BigDecimal max = base.multiply(BigDecimal.valueOf(1 + driftPercent / 100.0)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal min = base.multiply(BigDecimal.valueOf(1 - driftPercent / 100.0)).setScale(2, RoundingMode.HALF_UP);
        return moved.max(min).min(max);
    }

    /** What the thread does: tick, sleep, repeat, until someone calls interrupt(). */
    @Override public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(everyMillis);
                tick();
            }
        } catch (InterruptedException e) {
            // interrupt() was called while sleeping: just finish the thread
        }
    }

    /** Starts the ticker in a background (daemon) thread and returns that thread. */
    public Thread start() {
        Thread t = new Thread(this, "gold-rate-ticker");
        t.setDaemon(true);            // the program can exit even if this thread is still running
        t.start();
        return t;
    }
}
