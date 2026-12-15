package com.semiramis.tui;

import com.semiramis.repo.ReportTable;

/** Runs the same SQL reports as db/03_queries.sql and prints them as text tables. */
final class ReportsScreen extends MenuScreen {
    private static final String[] REPORTS = {
            "Invoice totals and payments",
            "Agency revenue and commission",
            "Cash drawer variances",
            "Showcase stock value"
    };

    ReportsScreen(AppContext ctx, Console console) { super(ctx, console); }

    @Override public String title() { return "Reports"; }

    @Override protected String[] options() { return REPORTS; }

    @Override protected void handle(int choice) {
        ReportTable table;
        switch (choice) {
            case 1:
                table = ctx.reports.invoiceTotals();
                break;
            case 2:
                table = ctx.reports.agencyCommissions();
                break;
            case 3:
                table = ctx.reports.drawerVariances();
                break;
            default:
                table = ctx.reports.stockValue();
                break;
        }
        console.println(console.bold(REPORTS[choice - 1]));
        TextTable.from(table).print(console);
    }
}
