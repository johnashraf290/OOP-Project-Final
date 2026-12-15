package com.semiramis.tui;

import com.semiramis.exception.ValidationException;
import com.semiramis.model.Metal;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Locale;

/** Live gold rate: switch the simulated feed on/off, type a rate by hand, and watch the recent history. */
final class RatesScreen extends MenuScreen {
    private final RatesBoard board;

    RatesScreen(AppContext ctx, Console console, RatesBoard board) {
        super(ctx, console);
        this.board = board;
    }

    @Override public String title() { return "Gold rates & live feed"; }

    @Override protected void beforeMenu() { console.println(board.statusLine(console)); }

    @Override protected String[] options() {
        String live = board.isLive() ? "Switch live feed OFF" : "Switch live feed ON (rate moves every 3 seconds)";
        return new String[] { live, "Set a rate by hand", "Show rate history (live chart)" };
    }

    @Override protected void handle(int choice) {
        switch (choice) {
            case 1:
                toggleLive();
                break;
            case 2:
                setRate();
                break;
            case 3:
                printHistory();
                break;
            default:
                break;
        }
    }

    private void toggleLive() {
        if (board.metals().isEmpty()) throw new ValidationException("No metal rates are loaded, so there is nothing to move");
        if (board.isLive()) {
            board.stopLive();
            console.ok("Live feed is OFF");
        } else {
            board.startLive();
            console.ok("Live feed is ON - open invoices re-price until the first payment");
        }
    }

    private void setRate() {
        Metal m = console.choose("Metal", board.metals(), null);
        BigDecimal rate = console.askDecimal("New sell rate for " + m + " (EGP per gram)");
        ctx.goldFeed.publish(m, rate);
        console.ok(m + " is now " + String.format(Locale.US, "%,.2f", ctx.goldFeed.sellRate(m)) + " EGP/g");
    }

    void printHistory() {
        if (board.metals().isEmpty()) throw new ValidationException("No metal rates are loaded");
        for (Metal m : board.metals()) {
            ArrayList<BigDecimal> values = ctx.rateHistory.ratesFor(m.getId());
            BigDecimal min = values.isEmpty() ? BigDecimal.ZERO : values.get(0);
            BigDecimal max = min;
            for (BigDecimal v : values) {
                min = min.min(v);
                max = max.max(v);
            }
            console.println(String.format(Locale.US, "  %-14s %s", m, TextChart.sparkline(values)));
            console.println(console.dim(String.format(Locale.US, "  %-14s %d readings, low %,.2f  high %,.2f  now %,.2f",
                    "", values.size(), min, max, ctx.goldFeed.sellRate(m))));
        }
    }
}
