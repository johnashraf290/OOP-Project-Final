package com.semiramis.tui;

import com.semiramis.service.Kpis;
import com.semiramis.service.SalesAnalytics;

/**
 * Manager's dashboard. The numbers come from SalesAnalytics (plain Java, unit-tested); this class only prints them.
 * It is not a menu, so it implements Screen directly instead of extending MenuScreen.
 */
final class DashboardScreen implements Screen {
    private static final int BAR_WIDTH = 40;

    private final AppContext ctx;
    private final Console console;
    private final RatesScreen rates;

    DashboardScreen(AppContext ctx, Console console, RatesScreen rates) {
        this.ctx = ctx;
        this.console = console;
        this.rates = rates;
    }

    @Override public String title() { return "Dashboard"; }

    @Override public void open() {
        console.heading(title());
        try {
            show();
        } catch (InputClosedException e) {
            throw e;
        } catch (RuntimeException e) {
            console.report(e);
        }
        console.pause();
    }

    private void show() {
        console.println(console.dim("Loading the figures..."));
        SalesAnalytics a = SalesAnalytics.load(ctx.analytics);
        Kpis k = a.kpis();
        console.println(console.bold("Headline numbers"));
        console.println("  Revenue                 " + TextChart.egp(k.getRevenue()));
        console.println("  Invoices                " + k.getInvoices());
        console.println("  Average invoice         " + TextChart.egp(k.getAverageInvoice()));
        console.println("  Agency commission owed  " + TextChart.egp(k.getCommissionOwed()));
        console.println("  Best day                " + (k.getBestDay() == null ? "-" : k.getBestDay().toString()));
        console.println();
        console.println(console.bold("Revenue per day (EGP)"));
        TextChart.bars(console, a.dailyRevenue(), BAR_WIDTH);
        console.println();
        console.println(console.bold("Revenue by category (before invoice discounts)"));
        TextChart.bars(console, a.revenueByCategory(), BAR_WIDTH);
        console.println();
        console.println(console.bold("Commission owed per agency (EGP)"));
        TextChart.bars(console, a.commissionByAgency(), BAR_WIDTH);
        console.println();
        console.println(console.bold("Live gold rate"));
        rates.printHistory();
    }
}
