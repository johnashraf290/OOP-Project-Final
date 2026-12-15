package com.semiramis;

import static org.junit.jupiter.api.Assertions.*;

import com.semiramis.exception.ValidationException;
import com.semiramis.market.*;
import com.semiramis.model.*;
import com.semiramis.service.SaleService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Random;
import org.junit.jupiter.api.Test;

class LiveGoldRateTest {
    /** A test observer that only remembers what it was told. */
    private static class Recorder implements RateListener {
        final ArrayList<RateChange> seen = new ArrayList<>();
        @Override public void rateChanged(RateChange change) { seen.add(change); }
    }

    /** An observer that always fails. */
    private static class Broken implements RateListener {
        @Override public void rateChanged(RateChange change) { throw new IllegalStateException("boom"); }
    }

    private static final Metal GOLD = TestData.GOLD_18K;       // 3,900 EGP/g in the database

    @Test void feedFallsBackToTheDatabaseRateUntilSomethingIsPublished() {
        GoldRateFeed feed = new GoldRateFeed();
        assertEquals(new BigDecimal("3900"), feed.sellRate(GOLD));
        feed.publish(GOLD, new BigDecimal("3950.456"));
        assertEquals(new BigDecimal("3950.46"), feed.sellRate(GOLD));
    }

    @Test void everyObserverIsToldAboutAChange() {
        GoldRateFeed feed = new GoldRateFeed();
        Recorder a = new Recorder();
        Recorder b = new Recorder();
        feed.addListener(a);
        feed.addListener(b);
        feed.publish(GOLD, new BigDecimal("4000"));
        assertEquals(1, a.seen.size());
        assertEquals(1, b.seen.size());
        assertEquals(new BigDecimal("3900"), a.seen.get(0).getOldRate());
        assertEquals(new BigDecimal("4000.00"), a.seen.get(0).getNewRate());
        assertTrue(a.seen.get(0).isUp());
    }

    @Test void publishingTheSameRateNotifiesNobody() {
        GoldRateFeed feed = new GoldRateFeed();
        Recorder r = new Recorder();
        feed.addListener(r);
        feed.publish(GOLD, new BigDecimal("3900"));
        assertTrue(r.seen.isEmpty());
    }

    @Test void aBrokenObserverDoesNotSilenceTheOthers() {
        GoldRateFeed feed = new GoldRateFeed();
        Recorder r = new Recorder();
        feed.addListener(new Broken());
        feed.addListener(r);
        feed.publish(GOLD, new BigDecimal("4000"));
        assertEquals(1, r.seen.size());
    }

    @Test void nonPositiveRatesAreRejected() {
        GoldRateFeed feed = new GoldRateFeed();
        assertThrows(ValidationException.class, () -> feed.publish(GOLD, BigDecimal.ZERO));
        assertThrows(ValidationException.class, () -> feed.publish(GOLD, new BigDecimal("-5")));
    }

    @Test void openInvoiceFollowsTheLiveRate() {
        GoldRateFeed feed = new GoldRateFeed();
        SaleService svc = new TestData.FakeStore().service(feed);
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        svc.addJewelryLine(sale, "TAG-0001");
        assertEquals(Money.egp("26906.88"), sale.grandTotal());
        feed.publish(GOLD, new BigDecimal("4000"));
        assertTrue(svc.repriceOpenLines(sale));
        assertEquals(new BigDecimal("4000.00"), sale.getLines().get(0).getAppliedRate());
        assertEquals(Money.egp("27596.80"), sale.grandTotal());       // 6.16 g x 4000 + 12% making
    }

    @Test void aLineAddedAfterARateChangeUsesTheNewRate() {
        GoldRateFeed feed = new GoldRateFeed();
        SaleService svc = new TestData.FakeStore().service(feed);
        feed.publish(GOLD, new BigDecimal("4000"));
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        svc.addJewelryLine(sale, "TAG-0001");
        assertEquals(Money.egp("27596.80"), sale.grandTotal());
    }

    @Test void firstPaymentLocksThePrice() {
        GoldRateFeed feed = new GoldRateFeed();
        SaleService svc = new TestData.FakeStore().service(feed);
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        svc.addJewelryLine(sale, "TAG-0001");
        svc.pay(sale, "Cash", "EGP", new BigDecimal("1000"));
        assertTrue(sale.isPriceLocked());
        feed.publish(GOLD, new BigDecimal("4200"));
        assertFalse(svc.repriceOpenLines(sale));
        assertEquals(Money.egp("26906.88"), sale.grandTotal());
        assertThrows(ValidationException.class, () -> sale.replaceLine(0, sale.getLines().get(0)));
    }

    @Test void souvenirLinesAreNeverRepriced() {
        GoldRateFeed feed = new GoldRateFeed();
        SaleService svc = new TestData.FakeStore().service(feed);
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        svc.addProductLine(sale, "PP-SCRL-006", 1);
        feed.publish(GOLD, new BigDecimal("4200"));
        assertFalse(svc.repriceOpenLines(sale));
        assertEquals(Money.egp("400.00"), sale.grandTotal());
    }

    @Test void discountIsRecalculatedAfterRepricing() {
        GoldRateFeed feed = new GoldRateFeed();
        SaleService svc = new TestData.FakeStore().service(feed);
        Sale sale = svc.startSale(TestData.cashier(), TestData.vip(), null);        // VIP: 10%
        svc.addJewelryLine(sale, "TAG-0001");
        assertEquals(Money.egp("2690.69"), sale.getDiscount());
        feed.publish(GOLD, new BigDecimal("4000"));
        svc.repriceOpenLines(sale);
        assertEquals(Money.egp("2759.68"), sale.getDiscount());
    }

    @Test void buyRateIsClampedWhenTheSellRateFallsBelowIt() {
        Metal low = new Metal(GOLD, new BigDecimal("3600"));      // database buy rate is 3,700
        assertEquals(new BigDecimal("3600"), low.getSellPerGram());
        assertEquals(new BigDecimal("3600"), low.getBuyPerGram());
    }

    @Test void randomWalkStaysInsideTheDriftBand() {
        GoldRateFeed feed = new GoldRateFeed();
        ArrayList<Metal> metals = new ArrayList<>();
        metals.add(GOLD);
        RateTicker ticker = new RateTicker(feed, metals, new Random(42), 0.5, 2.0, 1000);
        for (int i = 0; i < 2000; i++) {
            ticker.tick();
            BigDecimal r = feed.sellRate(GOLD);
            assertTrue(r.compareTo(new BigDecimal("3822.00")) >= 0 && r.compareTo(new BigDecimal("3978.00")) <= 0,
                    "rate left the band: " + r);
        }
    }

    @Test void tickerThreadStopsWhenInterrupted() throws InterruptedException {
        GoldRateFeed feed = new GoldRateFeed();
        ArrayList<Metal> metals = new ArrayList<>();
        metals.add(GOLD);
        Thread t = new RateTicker(feed, metals, new Random(1), 0.5, 2.0, 10).start();
        Thread.sleep(100);
        t.interrupt();
        t.join(2000);
        assertFalse(t.isAlive());
    }

    @Test void historyKeepsOnlyTheLatestPoints() {
        GoldRateFeed feed = new GoldRateFeed();
        RateHistory history = new RateHistory(3);
        feed.addListener(history);
        history.seed(GOLD.getId(), GOLD.getSellPerGram());
        for (int i = 1; i <= 5; i++) feed.publish(GOLD, new BigDecimal(3900 + i));
        ArrayList<BigDecimal> pts = history.ratesFor(GOLD.getId());
        assertEquals(3, pts.size());
        assertEquals(new BigDecimal("3905.00"), pts.get(2));
    }
}
